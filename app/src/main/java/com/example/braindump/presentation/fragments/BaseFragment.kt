package com.example.braindump.presentation.fragments

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.fragment.app.Fragment
import com.example.braindump.R

abstract class BaseFragment(
    @LayoutRes private val layoutRes: Int,
    private val headerTitle: String? = null
) : Fragment(layoutRes) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set the title if it's provided and the view exists in the layout
        headerTitle?.let { title ->
            view.findViewById<TextView>(R.id.txtSubtitle)?.text = title
        }
    }
}