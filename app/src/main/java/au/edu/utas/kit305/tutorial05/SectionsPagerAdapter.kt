package com.example.week05tabs.ui.main

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import au.edu.utas.kit305.tutorial05.SummaryFragment
import au.edu.utas.kit305.tutorial05.TimelineFragment

private val TAB_TITLES = arrayOf(
    "Students",
    "Grades"
)

class SectionsPagerAdapter(fm: FragmentManager)
    : FragmentStatePagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

    override fun getItem(position: Int): Fragment {
        // getItem is called to instantiate the fragment for the given page.
        // Return a PlaceholderFragment (defined as a static inner class below).
        return when (position)
        {
            0 -> SummaryFragment()
            1 -> TimelineFragment()
            else -> SummaryFragment()
        }
    }

    override fun getPageTitle(position: Int): CharSequence {
        return TAB_TITLES[position]
    }

    override fun getCount(): Int {
        // Show 2 total pages.
        return 2
    }
}