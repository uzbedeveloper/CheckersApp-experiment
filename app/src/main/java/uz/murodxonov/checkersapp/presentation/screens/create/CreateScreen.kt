package uz.murodxonov.checkersapp.presentation.screens.create

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import by.kirich1409.viewbindingdelegate.viewBinding
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import uz.murodxonov.checkersapp.R
import uz.murodxonov.checkersapp.databinding.FragmentCreateBinding
import uz.murodxonov.checkersapp.databinding.FragmentHomeBinding
import uz.murodxonov.checkersapp.domain.models.GameCollection
import uz.murodxonov.checkersapp.domain.repository.GameData

class CreateScreen: Fragment(R.layout.fragment_create) {

    private val binding: FragmentCreateBinding by viewBinding(FragmentCreateBinding::bind)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val firestore = FirebaseFirestore.getInstance()

        binding.createGame.setOnClickListener {

            val userName = binding.edtUser.text.toString().trim()
            val roomName = binding.edtRoom.text.toString().trim()

            if (userName.isEmpty()){
                Toast.makeText(requireContext(), "Ma'lumot to'liq kiriting", Toast.LENGTH_SHORT)
                    .show()
                binding.edtUser.error = "Ma'lumot kiriting"
                return@setOnClickListener
            }
            if (roomName.isEmpty()){
                Toast.makeText(requireContext(), "Ma'lumot to'liq kiriting", Toast.LENGTH_SHORT)
                    .show()
                binding.edtRoom.error = "Ma'lumot kiriting"
                return@setOnClickListener
            }



            lifecycleScope.launch {

                binding.loader.visibility = View.VISIBLE

                val randomNum = System.currentTimeMillis().toString().takeLast(6)
                GameData.gameCode = randomNum
                val gameCollection = if (binding.switchSide.isChecked) {
                    GameCollection(userName,"waiting....", randomNum,roomName,"waiting for opponent...",
                        GameData.getBoard())
                }else{
                    GameCollection("waiting....",userName, randomNum,roomName,"waiting for opponent...",
                        GameData.getBoard())
                }

//                val gameCollection = GameData.chessBoard

                val collection = firestore.collection("games")
                    .document(randomNum)
                    .set(gameCollection)

                collection.await()
                collection.addOnSuccessListener{
                    binding.loader.visibility = View.GONE
                    Toast.makeText(requireContext(), "O'yin yaratildi", Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.action_createScreen_to_gameScreen)
                }
                collection.addOnFailureListener { it ->
                    binding.loader.visibility = View.GONE
                    Toast.makeText(requireContext(), "Xatolik bo'ldi -> ${it.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}