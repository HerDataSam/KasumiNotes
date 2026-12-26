package com.github.malitsplus.shizurunotes.ui

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.common.App
import com.github.malitsplus.shizurunotes.common.CrashManager
import com.github.malitsplus.shizurunotes.common.NotificationManager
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
import kotlin.random.Random
import kotlin.concurrent.thread
import androidx.core.content.edit
import androidx.core.view.isVisible

class MainActivity : AppCompatActivity(),
    UpdateManager.IActivityCallBack,
    SharedViewModelChara.MasterCharaCallBack {
    private lateinit var sharedEquipment: SharedViewModelEquipment
    private lateinit var sharedChara: SharedViewModelChara
    private lateinit var sharedClanBattle: SharedViewModelClanBattle
    private lateinit var sharedQuest: SharedViewModelQuest
    private lateinit var binding: ActivityMainBinding

    private companion object {
        const val SELECTION = "selection"
        const val RESTORED = "restored"

        /** 20% */
        const val SPLASH_PICTURE_ONE_IN = 5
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
        if (savedInstanceState == null) chooseNextSplash()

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
            splashScreen.setSplashScreenTheme(if (Random.nextInt(SPLASH_PICTURE_ONE_IN) == 0) R.style.SplashPicture else Resources.ID_NULL)
        }
    }

    private fun setupContent() {
        selectionState.ready = true
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        setupViews()

        if (intent?.action == Intent.ACTION_SEND && "text/plain" == intent.type) {
            processIntentExtra(intent)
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
        val restore = selectionState.restore(
            ViewModelProvider(this), pendingState?.getBundle(SELECTION) ?: Bundle.EMPTY
        )
        thread(start = true) {
            val succeeded = try {
                restore()
            } catch (ex: Exception) {
                LogUtils.file(LogUtils.E, "restoreSelection", ex.message, ex.stackTrace)
                false
            }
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
        NotificationManager.get().loadData()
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
        binding.bottomNavView.setOnItemSelectedListener { item ->
            // The default handling restores the screen opened from My Page, which makes My Page unreachable
            if (item.itemId == R.id.nav_today)
                navController.popBackStack(R.id.nav_today, inclusive = false, saveState = true)
            else
                NavigationUI.onNavDestinationSelected(item, navController)
        }
        updateBottomNavigation()
    }

    // Screens that hide it. The next screen is attached before the previous one is detached
    private var bottomNavigationHiders = 0

    private fun updateBottomNavigation() {
        // When the activity is restored, fragments call onAttach before binding is initialised
        if (::binding.isInitialized) binding.bottomNavView.isVisible = bottomNavigationHiders == 0
    }

    /** Called once after each [hideBottomNavigation] */
    fun showBottomNavigation() {
        bottomNavigationHiders--
        updateBottomNavigation()
    }

    fun hideBottomNavigation() {
        bottomNavigationHiders++
        updateBottomNavigation()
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
