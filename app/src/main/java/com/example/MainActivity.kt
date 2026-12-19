package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppTab
import com.example.ui.GroupAppViewModel
import com.example.ui.screens.JoinScreen
import com.example.ui.screens.MembersScreen
import com.example.ui.screens.WebFormScreen
import com.example.ui.theme.GroupAppTheme
import com.example.ui.theme.LocalSemanticColors

class MainActivity : ComponentActivity() {
    private val viewModel: GroupAppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GroupAppTheme {
                GroupAppRoot(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupAppRoot(viewModel: GroupAppViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val members by viewModel.members.collectAsStateWithLifecycle()
    val semantic = LocalSemanticColors.current

    BackHandler(enabled = currentTab != AppTab.JOIN) {
        viewModel.selectTab(AppTab.JOIN)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_logo),
                            contentDescription = stringResource(R.string.cd_app_logo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = when (currentTab) {
                                AppTab.JOIN -> stringResource(R.string.app_name)
                                AppTab.MEMBERS -> stringResource(R.string.members_title)
                                AppTab.WEB_FORM -> stringResource(R.string.web_form_title)
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = semantic.navyTitle
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    selected = currentTab == AppTab.JOIN,
                    onClick = { viewModel.selectTab(AppTab.JOIN) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.JOIN) Icons.Filled.GroupAdd else Icons.Outlined.GroupAdd,
                            contentDescription = stringResource(R.string.tab_join)
                        )
                    },
                    label = { Text(stringResource(R.string.tab_join)) },
                    colors = navItemColors(),
                    modifier = Modifier.testTag("nav_tab_join")
                )

                NavigationBarItem(
                    selected = currentTab == AppTab.MEMBERS,
                    onClick = { viewModel.selectTab(AppTab.MEMBERS) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (members.isNotEmpty()) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ) {
                                        Text(members.size.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (currentTab == AppTab.MEMBERS) Icons.Filled.Groups else Icons.Outlined.Groups,
                                contentDescription = stringResource(R.string.tab_members)
                            )
                        }
                    },
                    label = { Text(stringResource(R.string.tab_members)) },
                    colors = navItemColors(),
                    modifier = Modifier.testTag("nav_tab_members")
                )

                NavigationBarItem(
                    selected = currentTab == AppTab.WEB_FORM,
                    onClick = { viewModel.selectTab(AppTab.WEB_FORM) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.WEB_FORM) Icons.Filled.Code else Icons.Outlined.Code,
                            contentDescription = stringResource(R.string.tab_web_form)
                        )
                    },
                    label = { Text(stringResource(R.string.tab_web_form)) },
                    colors = navItemColors(),
                    modifier = Modifier.testTag("nav_tab_web_form")
                )
            }
        }
    ) { innerPadding ->
        Crossfade(
            targetState = currentTab,
            label = "tab_crossfade",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { tab ->
            when (tab) {
                AppTab.JOIN -> JoinScreen(
                    uiState = formState,
                    onFullNameChange = viewModel::onFullNameChange,
                    onEmailChange = viewModel::onEmailChange,
                    onEmailDone = viewModel::validateEmailNow,
                    onGroupSelected = viewModel::onGroupSelected,
                    onRoleSelected = viewModel::onRoleSelected,
                    onInterestToggled = viewModel::onInterestToggled,
                    onTermsChange = viewModel::onTermsChange,
                    onSubmit = viewModel::submitForm,
                    onReset = viewModel::resetForm,
                    onSeeMembers = { viewModel.selectTab(AppTab.MEMBERS) }
                )

                AppTab.MEMBERS -> MembersScreen(
                    members = members,
                    onDeleteMember = viewModel::deleteMember,
                    onGoToJoin = { viewModel.selectTab(AppTab.JOIN) }
                )

                AppTab.WEB_FORM -> WebFormScreen(
                    htmlSource = viewModel.htmlSource
                )
            }
        }
    }
}

@Composable
private fun navItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.primary,
    selectedTextColor = MaterialTheme.colorScheme.primary,
    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
    unselectedIconColor = LocalSemanticColors.current.slateBody,
    unselectedTextColor = LocalSemanticColors.current.slateBody
)
