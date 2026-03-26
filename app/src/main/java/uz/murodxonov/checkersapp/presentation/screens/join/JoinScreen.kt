package uz.murodxonov.checkersapp.presentation.screens.join

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import by.kirich1409.viewbindingdelegate.viewBinding
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import uz.murodxonov.checkersapp.R
import uz.murodxonov.checkersapp.databinding.FragmentJoinBinding
import uz.murodxonov.checkersapp.domain.models.ListFromFirebase
import uz.murodxonov.checkersapp.domain.repository.InnerList
import java.util.HashMap

class JoinScreen : Fragment(R.layout.fragment_join) {

    private val binding: FragmentJoinBinding by viewBinding(FragmentJoinBinding::bind)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val firestore = FirebaseFirestore.getInstance()


        binding.joinGame.setOnClickListener {

            binding.loader.visibility = View.VISIBLE

            val code = binding.edtCode.text.toString().trim()

            if (code.isEmpty()) {
                Toast.makeText(requireContext(), "Code kiriting", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val docRef = firestore.collection("games").document(code)
            docRef.addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, e ->
                Log.d("TTT", "data=$snapshot")

                if (e==null && snapshot?.data !=null){
                    Log.d("TTT","spapshot = ${snapshot?.data}")
                    val name = snapshot?.data?.get("gameName")
                    val userWhiteName = snapshot?.data?.get("whitePlayer")
                    val userBlackName = snapshot?.data?.get("blackPlayer")
                    val gameID = snapshot?.data?.get("gameID")
                    val status = snapshot?.data?.get("status")
                    val gameList = snapshot?.data?.get("gameData")
                    Log.d("TTT","gameName= $name")
                    Log.d("TTT","gameID= $gameID")
                    Log.d("TTT","status= $status")
                    Log.d("TTT","WhitePlayer= $userWhiteName")
                    Log.d("TTT","BlackPlayer= $userBlackName")
                    Log.d("TTT","gameList= $gameList")

                    val gameData = gameList as HashMap<String, InnerList>
                    Log.d("TTT", "gameData hashmap: ${gameData["numbers"]}")
                    Log.d("TTT", "onViewCreated: ${gameData}")
                }else{
                    Toast.makeText(requireContext(), "Code noto'g'ri", Toast.LENGTH_SHORT).show()
                }

                if (snapshot?.data==null){
                    Toast.makeText(requireContext(), "Code noto'g'ri", Toast.LENGTH_SHORT).show()
                }
                binding.loader.visibility = View.INVISIBLE

            }
        }
    }
}