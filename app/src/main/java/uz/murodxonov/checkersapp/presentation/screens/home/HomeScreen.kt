package uz.murodxonov.checkersapp.presentation.screens.home

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import by.kirich1409.viewbindingdelegate.viewBinding
import uz.murodxonov.checkersapp.R
import uz.murodxonov.checkersapp.databinding.FragmentHomeBinding

class HomeScreen: Fragment(R.layout.fragment_home) {

    private val binding: FragmentHomeBinding by viewBinding(FragmentHomeBinding::bind)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.createGame.setOnClickListener {
            findNavController().navigate(R.id.action_homeScreen_to_createScreen)
        }

        binding.joinGame.setOnClickListener {
            findNavController().navigate(R.id.action_homeScreen_to_joinScreen)
        }
    }
}