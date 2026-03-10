package com.example.taskscheduler.fragments

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import com.example.taskscheduler.database.DatabaseHelper
import com.example.taskscheduler.database.Project
import com.example.taskscheduler.database.Task
import com.example.taskscheduler.databinding.FragmentCreateTaskBinding
import com.example.taskscheduler.notification.NotificationReceiver
import java.util.*

class CreateTaskFragment : Fragment() {

    private var _binding: FragmentCreateTaskBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private var selectedCategory = "Work"
    private var selectedDate = ""
    private var selectedStartTime = ""
    private var selectedEndTime = ""
    private var selectedProjectId = -1
    private var projectList = listOf<Project>()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())

        setupCategoryButtons()
        setupDateTimePickers()
        setupProjectSpinner()
        setupCreateButton()
        setupBackButton()
    }

    private fun setupCategoryButtons() {
        val buttons = listOf(
            binding.btnCategoryWork to "Work",
            binding.btnCategoryLife to "Life",
            binding.btnCategoryStudy to "Study"
        )
        buttons.forEach { (btn, category) ->
            btn.setOnClickListener {
                selectedCategory = category
                updateCategorySelection(category)
            }
        }
        updateCategorySelection("Work")
    }

    private fun updateCategorySelection(selected: String) {
        binding.btnCategoryWork.alpha = if (selected == "Work") 1f else 0.5f
        binding.btnCategoryLife.alpha = if (selected == "Life") 1f else 0.5f
        binding.btnCategoryStudy.alpha = if (selected == "Study") 1f else 0.5f
    }

    private fun setupDateTimePickers() {
        binding.btnPickDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, y, m, d ->
                selectedDate = String.format(Locale.getDefault(), "%d-%d-%d", y, m + 1, d)
                binding.tvSelectedDate.text = selectedDate
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnPickStartTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(requireContext(), { _, h, m ->
                selectedStartTime = String.format(Locale.getDefault(), "%02d:%02d", h, m)
                binding.tvSelectedTime.text = String.format(Locale.getDefault(), "%s - %s", selectedStartTime, selectedEndTime)
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }

        binding.btnPickEndTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(requireContext(), { _, h, m ->
                selectedEndTime = String.format(Locale.getDefault(), "%02d:%02d", h, m)
                binding.tvSelectedTime.text = String.format(Locale.getDefault(), "%s - %s", selectedStartTime, selectedEndTime)
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }
    }

    private fun setupProjectSpinner() {
        projectList = dbHelper.getAllProjects()

        // "Байхгүй" гэсэн сонголт эхэнд нэмнэ
        val spinnerItems = mutableListOf("— Project сонгохгүй —")
        spinnerItems.addAll(projectList.map { it.title })

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            spinnerItems
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerProject.adapter = adapter

        binding.spinnerProject.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>, view: View?,
                    position: Int, id: Long
                ) {
                    // 0-р байрлал = "сонгохгүй", 1-ээс эхлэн project
                    selectedProjectId = if (position == 0) -1
                    else projectList[position - 1].id
                }
                override fun onNothingSelected(parent: AdapterView<*>) {
                    selectedProjectId = -1
                }
            }
    }

    private fun setupCreateButton() {
        binding.btnCreateTask.setOnClickListener {
            val title = binding.etTaskName.text.toString().trim()
            val desc = binding.etTaskDescription.text.toString().trim()

            if (title.isEmpty()) {
                binding.etTaskName.error = "Нэр оруулна уу"
                return@setOnClickListener
            }
            if (selectedDate.isEmpty()) {
                Toast.makeText(context, "Огноо сонгоно уу", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val task = Task(
                title = title,
                description = desc,
                date = selectedDate,
                startTime = selectedStartTime,
                endTime = selectedEndTime,
                category = selectedCategory,
                remindMe = binding.switchRemind.isChecked,
                projectId = selectedProjectId
            )

            val id = dbHelper.insertTask(task)

            if (binding.switchRemind.isChecked && selectedStartTime.isNotEmpty()) {
                scheduleNotification(task, id.toInt())
            }

            Toast.makeText(context, "Даалгавар үүслээ!", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    private fun scheduleNotification(task: Task, taskId: Int) {
        val alarmManager = requireContext().getSystemService(AlarmManager::class.java)

        // Check for exact alarm permission for Android 12+ (API 31+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent().apply {
                    action = android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                }
                startActivity(intent)
                return
            }
        }

        val intent = Intent(requireContext(), NotificationReceiver::class.java).apply {
            putExtra("task_title", task.title)
            putExtra("task_time", task.startTime)
            putExtra("notif_id", taskId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), taskId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            val parts = task.date.split("-")
            val timeParts = task.startTime.split(":")
            val cal = Calendar.getInstance().apply {
                set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt(),
                    timeParts[0].toInt(), timeParts[1].toInt(), 0)
            }

            alarmManager.setExact(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pendingIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupBackButton() {
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
