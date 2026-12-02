package com.example.safeopsrafael.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.safeopsrafael.R
import com.example.safeopsrafael.data.local.AppDatabase
import com.example.safeopsrafael.data.repository.SafetyRepositoryImpl
import com.example.safeopsrafael.domain.model.InspectionModule
import com.example.safeopsrafael.ui.screens.*
import com.example.safeopsrafael.ui.theme.SafeOpsRafaelTheme
import com.example.safeopsrafael.ui.viewmodel.InspectionViewModel

// Helper para instanciar el ViewModel compartido entre todos los Fragments
abstract class BaseSafeOpsFragment : Fragment() {
    protected val sharedViewModel: InspectionViewModel by activityViewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val appContext = requireContext().applicationContext
                val db = AppDatabase.getDatabase(appContext)
                val repo = SafetyRepositoryImpl(appContext, db.incidenceDao())
                return InspectionViewModel(repo) as T
            }
        }
    }

    protected fun composeContent(content: @androidx.compose.runtime.Composable () -> Unit): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                SafeOpsRafaelTheme {
                    content()
                }
            }
        }
    }
}

// 1. FRAGMENT DE AUTENTICACIÓN (Usuario Final y Administrador)
class LoginFragment : BaseSafeOpsFragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return composeContent {
            LoginScreen(
                onLoginSuccess = { role ->
                    if (role == "ADMIN") {
                        findNavController().navigate(R.id.action_login_to_admin)
                    } else {
                        findNavController().navigate(R.id.action_login_to_dashboard)
                    }
                }
            )
        }
    }
}

// 2. FRAGMENT PANEL PRINCIPAL INSPECTOR (Usuario Final)
class DashboardFragment : BaseSafeOpsFragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return composeContent {
            DashboardScreen(
                viewModel = sharedViewModel,
                onNavigateToChecklist = { module ->
                    val args = bundleOf("moduleName" to module.name)
                    findNavController().navigate(R.id.action_dashboard_to_checklist, args)
                },
                onNavigateToMap = { findNavController().navigate(R.id.action_dashboard_to_map) },
                onNavigateToHistory = { findNavController().navigate(R.id.action_dashboard_to_history) },
                onLogout = { findNavController().navigate(R.id.action_to_login) }
            )
        }
    }
}

// 3. FRAGMENT PANEL ADMINISTRADOR
class AdminFragment : BaseSafeOpsFragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return composeContent {
            AdminScreen(
                viewModel = sharedViewModel,
                onNavigateToMap = { findNavController().navigate(R.id.action_admin_to_map) },
                onLogout = { findNavController().navigate(R.id.action_to_login) }
            )
        }
    }
}

// 4. FRAGMENT DE CHECKLIST POR MÓDULO
class ChecklistFragment : BaseSafeOpsFragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val moduleStr = arguments?.getString("moduleName") ?: InspectionModule.EPP.name
        val module = try { InspectionModule.valueOf(moduleStr) } catch (_: Exception) { InspectionModule.EPP }

        return composeContent {
            ChecklistScreen(
                module = module,
                viewModel = sharedViewModel,
                onNavigateToEvidence = { itemId ->
                    val args = bundleOf("itemId" to itemId)
                    findNavController().navigate(R.id.action_checklist_to_evidence, args)
                },
                onBackClick = { findNavController().popBackStack() }
            )
        }
    }
}

// 5. FRAGMENT DE CAPTURA DE FOTO, VIDEO, VISTA PREVIA Y GPS
class EvidenceFragment : BaseSafeOpsFragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val itemId = arguments?.getInt("itemId") ?: -1
        return composeContent {
            EvidenceScreen(
                itemId = itemId,
                viewModel = sharedViewModel,
                onBackClick = { findNavController().popBackStack() }
            )
        }
    }
}

// 6. FRAGMENT DE MAPA Y UBICACIÓN GPS
class MapFragment : BaseSafeOpsFragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return composeContent {
            MapScreen(
                onBackClick = { findNavController().popBackStack() }
            )
        }
    }
}

// 7. FRAGMENT DE HISTORIAL DE HALLAZGOS
class HistoryFragment : BaseSafeOpsFragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return composeContent {
            HistoryScreen(
                viewModel = sharedViewModel,
                onBackClick = { findNavController().popBackStack() }
            )
        }
    }
}