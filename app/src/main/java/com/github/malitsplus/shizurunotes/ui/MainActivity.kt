package com.github.malitsplus.shizurunotes.ui

import android.os.Process
import android.os.SystemClock
import android.view.ViewTreeObserver
import androidx.annotation.RequiresApi
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.descendants
import androidx.core.view.isVisible
import androidx.core.widget.NestedScrollView
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.RecyclerView
import com.github.malitsplus.shizurunotes.ui.today.openScreen
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.App
import com.github.malitsplus.shizurunotes.common.CrashManager
import com.github.malitsplus.shizurunotes.common.ScheduleNotifications
import com.github.malitsplus.shizurunotes.common.UpdateManager
import com.github.malitsplus.shizurunotes.databinding.ActivityMainBinding
import com.github.malitsplus.shizurunotes.db.DBHelper
import com.github.malitsplus.shizurunotes.ui.calendar.CalendarViewModel
import com.github.malitsplus.shizurunotes.ui.shared.SelectionState
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelChara
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelClanBattle
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelEquipment
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelHatsune
import com.github.malitsplus.shizurunotes.ui.shared.SharedViewModelQuest
import com.github.malitsplus.shizurunotes.user.UserSettings
import com.github.malitsplus.shizurunotes.utils.FileUtils
import com.github.malitsplus.shizurunotes.utils.LogUtils
import com.google.android.material.snackbar.Snackbar
import java.util.concurrent.FutureTask
import kotlin.concurrent.thread
import kotlin.random.Random

class MainActivity : AppCompatActivity(),
    UpdateManager.IActivityCallBack,
    SharedViewModelChara.MasterCharaCallBack {
    private lateinit var sharedEquipment: SharedViewModelEquipment
    private lateinit var sharedChara: SharedViewModelChara
    private lateinit var sharedClanBattle: SharedViewModelClanBattle
    private lateinit var sharedQuest: SharedViewModelQuest
    private lateinit var binding: ActivityMainBinding

    companion object {
        const val EXTRA_NAV_TARGET = "navTarget"
        const val EXTRA_FOCUS_ID = "focusId"
        private const val SELECTION = "selection"
        private const val RESTORED = "restored"

        /** 20% */
        private const val SPLASH_PICTURE_ONE_IN = 5
        private const val SPLASH_PICTURE_CHOSEN = "splashPictureChosen"
        private const val MIN_SPLASH_MILLIS = 750L
        private const val MAX_SPLASH_MILLIS = 1900L
    }

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(App.localeManager.setLocale(base))
    }

    /***
     * After the system killed the process, screens can only be restored once the data and the selections in the ViewModels are restored.
     * Not null while waiting: only the progress bar is shown, then the activity is recreated with this state.
     */
    private var pendingState: Bundle? = null
    private lateinit var selectionState: SelectionState

    override fun onCreate(savedInstanceState: Bundle?) {
        selectionState = ViewModelProvider(this)[SelectionState::class.java]
        val processRestarted = savedInstanceState != null && !selectionState.ready
        if (processRestarted && checkDbFile()) pendingState = savedInstanceState
        super.onCreate(if (processRestarted) null else savedInstanceState)
        if (savedInstanceState == null) {
            chooseNextSplash()
            if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0) selectionState.notification = intent
        }

        if (pendingState == null) {
            setupContent()
        } else {
            setContentView(R.layout.activity_restoring)
        }

        val defaultCrashHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler(CrashManager(this, defaultCrashHandler))

        UpdateManager.with(this).setIActivityCallBack(this)

        setDefaultFontSizePreference()
        initSharedViewModels()
        if (checkDbFile()) {
            loadData()
            // Updates were not checked while waiting for the restore
            if (savedInstanceState?.getBoolean(RESTORED) == true && pendingState == null) checkUpdate()
        } else {
            checkUpdate()
            sharedChara.charaList.value = mutableListOf()
        }
    }

    /** The system shows the splash screen before the app runs, so the picture is chosen for the next start. Not possible before Android 12 */
    private fun chooseNextSplash() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val preference = UserSettings.get().preference
            if (preference.getBoolean(SPLASH_PICTURE_CHOSEN, false) && intent.hasCategory(Intent.CATEGORY_LAUNCHER)) extendSplashTime()
            val picture = Random.nextInt(SPLASH_PICTURE_ONE_IN) == 0
            splashScreen.setSplashScreenTheme(if (picture) R.style.SplashPicture else Resources.ID_NULL)
            preference.edit { putBoolean(SPLASH_PICTURE_CHOSEN, picture) }
        }
    }

    /** The system removes the splash screen with the first drawn frame, so that frame waits. Loading goes on meanwhile */
    @RequiresApi(Build.VERSION_CODES.S)
    private fun extendSplashTime() {
        val start = Process.getStartUptimeMillis()
        // Only when the process was started for this activity
        if (SystemClock.uptimeMillis() - start > MAX_SPLASH_MILLIS) return
        var end = 0L
        val content = findViewById<View>(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                val now = SystemClock.uptimeMillis()
                if (end == 0L) {
                    end = start + ((now - start) * 3 / 2).coerceIn(MIN_SPLASH_MILLIS, MAX_SPLASH_MILLIS)
                    content.postDelayed({ content.invalidate() }, end - now)
                }
                if (now < end) return false
                content.viewTreeObserver.removeOnPreDrawListener(this)
                return true
            }
        })
    }

    private fun setupContent() {
        selectionState.ready = true
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        setupViews()

        if (intent?.action == Intent.ACTION_SEND && "text/plain" == intent.type) {
            processIntentExtra(intent)
        }
        openNotification()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        selectionState.notification = intent
        // Otherwise opened once the screens are restored
        if (pendingState == null) openNotification()
    }

    /** Opens the screen of the clicked notification */
    private fun openNotification() {
        val target = selectionState.notification?.getIntExtra(EXTRA_NAV_TARGET, 0) ?: 0
        val focusId = selectionState.notification?.getIntExtra(EXTRA_FOCUS_ID, 0) ?: 0
        selectionState.notification = null
        binding.root.post {
            if (!isDestroyed && findNavController(R.id.nav_host_fragment).graph.findNode(target) != null) openScreen(target, focusId)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        pendingState?.let {
            outState.clear()
            outState.putAll(it)
            outState.putBoolean(RESTORED, true)
        } ?: outState.putBundle(SELECTION, selectionState.save(ViewModelProvider(this)))
    }

    private fun restoreSelection() {
        val provider = ViewModelProvider(this)
        val saved = pendingState?.getBundle(SELECTION) ?: Bundle.EMPTY
        thread(start = true) {
            fun succeeds(restore: () -> Boolean): Boolean = try {
                restore()
            } catch (ex: Exception) {
                LogUtils.file(LogUtils.E, "restoreSelection", ex.message, ex.stackTrace)
                false
            }
            // The selections share the ViewModels, so one tab after the other and the visible one last
            selectionState.savedTabs(saved).forEach { (tab, state) ->
                val isRestored = succeeds(selectionState.restore(provider, state))
                FutureTask { selectionState.addTab(provider, tab, state, isRestored) }.also { runOnUiThread(it) }.get()
            }
            val succeeded = succeeds(selectionState.restore(provider, saved))
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                if (succeeded) {
                    selectionState.ready = true
                    recreate()
                } else {
                    // The previous screen can't be restored, start from the first tab
                    pendingState = null
                    setupContent()
                    checkUpdate()
                }
            }
        }
    }

    private fun checkDbFile(): Boolean {
        return FileUtils.checkFileAndSize(
            FileUtils.getDbFilePath(), 50
        )
    }

    private fun loadData() {
        sharedEquipment.loadData()
        ScheduleNotifications.update(this)
    }

    private fun checkUpdate() {
        UpdateManager.get().checkAppVersion(true)
    }

    private fun initSharedViewModels() {
        sharedEquipment = ViewModelProvider(this)[SharedViewModelEquipment::class.java].apply {
            equipmentMap.observe(this@MainActivity, Observer {
                if (it.isNotEmpty()) {
                    sharedChara.loadData(it)
                }
            })
        }
        sharedChara = ViewModelProvider(this)[SharedViewModelChara::class.java].apply {
            callBack = this@MainActivity
            if (pendingState != null) {
                charaList.observe(this@MainActivity) { restoreSelection() }
            }
        }
        sharedClanBattle = ViewModelProvider(this)[SharedViewModelClanBattle::class.java]
        sharedQuest = ViewModelProvider(this)[SharedViewModelQuest::class.java]
    }

    override fun charaLoadFinished(succeeded: Boolean) {
        if (!selectionState.ready) return
        if (!succeeded) {
            showSnackBar(R.string.chara_load_failed)
        }
        checkUpdate()
    }

    override fun dbDownloadFinished() {
        thread(start = true) {
            //先关闭所有连接，释放sqliteHelper类中的所有旧版本数据库缓存
            DBHelper.get().close()
            synchronized(DBHelper::class.java) {
                UpdateManager.get().doDecompress()
            }
        }
    }

    override fun dbUpdateFinished() {
        clearData()
        loadData()
    }

    override fun prefabDownloadFinished() {
        thread {
            UpdateManager.get().doUnzip()
        }
    }

    override fun prefabUpdateFinished() {
        thread {
            UpdateManager.get().analyzeAndUpdatePrefab()
        }
    }

    override fun showSnackBar(@StringRes messageRes: Int) {
        Snackbar.make(binding.activityFrame, messageRes, Snackbar.LENGTH_LONG).show()
    }

    private fun clearData() {
        //不使用clear，直接赋空值以触发订阅者接收事件
        sharedEquipment.equipmentMap.value = mutableMapOf()
        sharedChara.charaList.value = mutableListOf()
        sharedQuest.questList.value = mutableListOf()
        sharedEquipment.selectedDrops.value = mutableListOf()
        ViewModelProvider(this)[SharedViewModelHatsune::class.java].hatsuneStageList.value = listOf()
        ViewModelProvider(this)[CalendarViewModel::class.java].clear()
    }

    private fun setDefaultFontSizePreference() {
        val pref = UserSettings.get().preference.getString(UserSettings.FONT_SIZE, "M") ?: "M"
        UserSettings.get().preference.edit { putString(UserSettings.FONT_SIZE, pref) }
    }

    // views
    private fun setupViews() {
        val hostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = hostFragment.navController
        binding.bottomNavView.setupWithNavController(navController)
        binding.bottomNavView.setOnItemSelectedListener { openTab(navController, it) }
        binding.bottomNavView.setOnItemReselectedListener {
            if (!navController.popBackStack(it.itemId, false)) scrollToTop(hostFragment)
        }
        selectionState.takeLostTabs().forEach { navController.clearBackStack(it) }
        // The only place that hides it. The other full screens are activities or windows of their own
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            // Android 15 and newer always draw behind the system bars. Older versions keep the space free and report none here
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            root.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            binding.bottomNavView.isVisible = !insets.isVisible(WindowInsetsCompat.Type.ime())
            WindowInsetsCompat.CONSUMED
        }
    }

    /** Each tab keeps its screens and their selections */
    private fun openTab(navController: NavController, item: MenuItem): Boolean {
        val from = binding.bottomNavView.selectedItemId
        if (from == R.id.nav_today) selectionState.todayScreen = screenAboveToday(navController)
        selectionState.switchTab(ViewModelProvider(this), from, item.itemId)
        if (item.itemId != R.id.nav_today) {
            // Its result is false when a deeper screen of the tab is restored, but the tab is open
            NavigationUI.onNavDestinationSelected(item, navController)
            return true
        }
        // My Page is below the other tabs and can't be saved with its own id, so its next screen is restored
        navController.popBackStack(R.id.nav_today, inclusive = false, saveState = true)
        if (selectionState.todayScreen != 0) {
            navController.navigate(selectionState.todayScreen, null, navOptions {
                launchSingleTop = true
                restoreState = true
            })
        }
        return true
    }

    @SuppressLint("RestrictedApi")
    private fun screenAboveToday(navController: NavController): Int =
        navController.currentBackStack.value.dropWhile { it.destination.id != R.id.nav_today }.getOrNull(1)?.destination?.id ?: 0

    /** Opens the first screen of a tab from another screen */
    fun openTab(id: Int) {
        binding.bottomNavView.selectedItemId = id
        findNavController(R.id.nav_host_fragment).popBackStack(id, false)
    }

    private fun scrollToTop(hostFragment: NavHostFragment) {
        val view = hostFragment.childFragmentManager.primaryNavigationFragment?.view as? ViewGroup ?: return
        view.descendants.filter { it.canScrollVertically(-1) && it.getGlobalVisibleRect(Rect()) }.forEach {
            when (it) {
                is RecyclerView -> it.smoothScrollToPosition(0)
                is NestedScrollView -> it.smoothScrollTo(0, 0)
                is ScrollView -> it.smoothScrollTo(0, 0)
            }
        }
    }

    // intent
    private fun processIntentExtra(intent: Intent) {
        intent.getStringExtra(Intent.EXTRA_TEXT)?.let {
            UpdateManager.get().setInputString(it)
        }
        intent.getStringExtra("userData")?.let {
            if (UserSettings.get().setUserData(it)) {
                showSnackBar(R.string.user_data_imported)
                //thread(start = true) {
                //    Thread.sleep(500)
                //    ProcessPhoenix.triggerRebirth(this)
                //}
            } else {
                showSnackBar(R.string.user_data_import_failed)
            }
        }
    }

    override fun externalDataApplied() {
        sharedChara.loadExternalData()
    }
}
