package com.nfsindustries.riloalarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.nfsindustries.riloalarm.databinding.FragmentFirstBinding
import java.util.Calendar

class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonFirst.setOnClickListener {
            checkAndSetAlarm()
        }
    }

    private fun checkAndSetAlarm() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        // Check if the app has the permission to schedule exact alarms
        if (alarmManager.canScheduleExactAlarms()) {
            setAlarm()
        } else {
            // The permission is not granted, so we need to ask the user to grant it
            Toast.makeText(
                requireContext(),
                "Please grant permission to schedule exact alarms",
                Toast.LENGTH_LONG
            ).show()
            // Create an intent to open the settings screen for the app
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                // Optionally, you can specify your app's package to go directly to its settings
                data = Uri.fromParts("package", requireContext().packageName, null)
            }
            startActivity(intent)
        }
    }

    private fun setAlarm() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val alarmIntent = Intent(requireContext(), AlarmReceiver::class.java)
        // Use FLAG_IMMUTABLE for PendingIntents for security best practices
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), 0, alarmIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // Set the alarm to trigger after 10 seconds
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = System.currentTimeMillis() + 10000

        // Use the appropriate method based on the Android version
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )

        Toast.makeText(requireContext(), "Alarm set in 10 seconds", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
