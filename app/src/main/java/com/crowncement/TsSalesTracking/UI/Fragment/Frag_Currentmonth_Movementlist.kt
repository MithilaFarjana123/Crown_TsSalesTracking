package com.crowncement.TsSalesTracking.UI.Fragment

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import com.crowncement.TsSalesTracking.R
import com.crowncement.TsSalesTracking.UI.viewmodel.MovementViewModel
import com.crowncement.TsSalesTracking.UI.viewmodelfactory.MovementViewModelFactory
import com.crowncement.TsSalesTracking.common.Status
import com.crowncement.TsSalesTracking.common.Utility
import com.crowncement.TsSalesTracking.data.Adapter.MovementAppChildOneAdapter
import com.crowncement.TsSalesTracking.data.Model.EmpInfo
import com.crowncement.TsSalesTracking.data.Model.MovementPlanChild1
import com.crowncement.TsSalesTracking.databinding.FragCurrentmonthMovementlistBinding
import java.util.Calendar


class Frag_Currentmonth_Movementlist : Fragment() {

    private var _binding: FragCurrentmonthMovementlistBinding? = null
    private val binding get() = _binding!!

    lateinit var movementViewModel: MovementViewModel
    lateinit var empList: ArrayList<EmpInfo>
    lateinit var planList: ArrayList<MovementPlanChild1>

    lateinit var loadingAnim: Dialog

    var user = ""
    var appStatus = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragCurrentmonthMovementlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    // Everything that touches the views / loads data is done here (not in onCreate),
    // so binding is never null and the list reloads every time the screen is opened.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setHasOptionsMenu(true)

        MovementViewModelFactory()
        setupViewModel()

        user = Utility.getValueByKey(requireActivity(), "username")!!

        loadingAnim = Utility.baseLoadingAnimation(
            requireActivity(),
            Dialog(requireActivity()),
            "P l e a s e    w a i t"
        )

        loadingAnim.show()

        // Current month and current year
        val now = Calendar.getInstance()
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH) + 1      // 1..12

        movementPlanList(user, year.toString(), month.toString())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Clear ViewBinding reference
        _binding = null
    }

    private fun setupViewModel() {
        movementViewModel = ViewModelProviders.of(
            this.requireActivity(),
            MovementViewModelFactory()
        )[MovementViewModel::class.java]
    }

    private fun movementPlanList(empID: String, year: String, month: String) {

        // viewLifecycleOwner: the observer stops when the view is destroyed,
        // so binding can never be null inside the callback.
        movementViewModel.movementPlanList(empID, year, month)?.observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {

                    it.responseData?.let { res ->

                        if (res.code.toString() == "200") {

                            planList = arrayListOf()
                            planList.addAll(res.data)
                            appStatus = res.plnStatus.toString()

                            if (res.plnStatus == "Approved") {
                                binding.listStatus.setText("Your movement plan has been approved.")
                                binding.listStatus.setTextColor(Color.parseColor("#007D4C"))

                            } else if (res.plnStatus == "") {
                                binding.listStatus.setText("Please submit your movement plan.")

                            } else if (res.plnStatus == "Submitted") {
                                binding.listStatus.setText("Your movement plan is not approved yet.")
                                binding.listStatus.setTextColor(Color.parseColor("#FC9E14"))
                            }

                            loadMovementDateInfo(res.data, res.plnStatus.toString())

                        } else {
                            Utility.getBaseMessage(
                                requireActivity(),
                                "Sorry,\nyou don't have any movement plan",
                                res.message.toString(),
                                R.drawable.error_white,
                                0
                            )
                        }

                        loadingAnim.dismiss()
                    }
                }
                Status.LOADING -> {

                }
                Status.ERROR -> {
                    loadingAnim.dismiss()
                    Toast.makeText(requireContext(), it.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun loadMovementDateInfo(dataList: ArrayList<MovementPlanChild1>, planStatus: String) {

        if (dataList.size > 0) {

            binding.rvEmpMovementL.visibility = View.VISIBLE
            val itemAdapter = MovementAppChildOneAdapter(dataList, planStatus)
            val manager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            binding.rvEmpMovementL.layoutManager = manager
            binding.rvEmpMovementL.adapter = itemAdapter

            itemAdapter.setOnItemClickListener(object :
                MovementAppChildOneAdapter.OnAdapterItemClickListener {

                override fun OnClick(v: View?, position: Int) {
                }
            })
        } else {
            binding.rvEmpMovementL.visibility = View.GONE
        }
    }

}