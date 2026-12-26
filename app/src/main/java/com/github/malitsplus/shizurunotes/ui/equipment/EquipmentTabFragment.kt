package com.github.malitsplus.shizurunotes.ui.equipment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.github.malitsplus.shizurunotes.R
import com.github.malitsplus.shizurunotes.databinding.FragmentEquipmentTabBinding
import com.google.android.material.tabs.TabLayoutMediator

class EquipmentTabFragment : Fragment() {

    private lateinit var binding: FragmentEquipmentTabBinding
    private lateinit var tabVM: EquipmentTabViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentEquipmentTabBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tabVM = ViewModelProvider(this)[EquipmentTabViewModel::class.java]
        with(binding) {
            equipmentTabPager.adapter = object : FragmentStateAdapter(this@EquipmentTabFragment) {
                override fun getItemCount() = EquipmentPage.values().size
                override fun createFragment(position: Int) = EquipmentPageFragment.newInstance(EquipmentPage.values()[position])
            }
            TabLayoutMediator(equipmentTabLayout, equipmentTabPager) { tab, position ->
                tab.setText(EquipmentPage.values()[position].title)
            }.attach()
            equipmentTabPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) = updateMenu(EquipmentPage.values()[position])
            })
        }
        setMenuListener()
    }

    private fun updateMenu(page: EquipmentPage) {
        with(binding.equipmentTabToolbar.menu) {
            setGroupVisible(R.id.menu_group_unique_order, page == EquipmentPage.UNIQUE)
            setGroupVisible(R.id.menu_group_ex_order, page == EquipmentPage.EX)
            setGroupVisible(R.id.menu_group_ex_filter, page == EquipmentPage.EX)
            findItem(
                when (tabVM.uniqueOrder.value) {
                    UniqueOrder.NAME -> R.id.menu_unique_name
                    UniqueOrder.POSITION -> R.id.menu_unique_position
                    else -> R.id.menu_unique_default
                }
            ).isChecked = true
            findItem(
                when (tabVM.exOrder.value) {
                    ExOrder.RARITY -> R.id.menu_ex_rarity
                    ExOrder.TALENT -> R.id.menu_ex_talent
                    else -> R.id.menu_ex_category
                }
            ).isChecked = true
            findItem(R.id.menu_ex_clan_battle).isChecked = tabVM.exClanBattleOnly.value == true
        }
    }

    private fun setMenuListener() {
        binding.equipmentTabToolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.menu_unique_default -> tabVM.uniqueOrder.value = UniqueOrder.DEFAULT
                R.id.menu_unique_name -> tabVM.uniqueOrder.value = UniqueOrder.NAME
                R.id.menu_unique_position -> tabVM.uniqueOrder.value = UniqueOrder.POSITION
                R.id.menu_ex_category -> tabVM.exOrder.value = ExOrder.CATEGORY
                R.id.menu_ex_rarity -> tabVM.exOrder.value = ExOrder.RARITY
                R.id.menu_ex_talent -> tabVM.exOrder.value = ExOrder.TALENT
                R.id.menu_ex_clan_battle -> tabVM.exClanBattleOnly.value = !it.isChecked
            }
            updateMenu(EquipmentPage.values()[binding.equipmentTabPager.currentItem])
            true
        }
    }
}
