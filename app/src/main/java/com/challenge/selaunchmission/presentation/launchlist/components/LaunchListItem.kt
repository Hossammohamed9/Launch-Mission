package com.challenge.selaunchmission.presentation.launchlist.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ChainStyle
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import coil3.compose.AsyncImage
import com.challenge.selaunchmission.R
import com.challenge.selaunchmission.common.presentation.extensions.lazyListItemPosition
import com.challenge.selaunchmission.domain.models.LaunchSnippet

@Composable
fun LaunchListItem(
    index: Int,
    launch: LaunchSnippet,
    onSelectLaunch: (LaunchSnippet) -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20f))
            .clickable { onSelectLaunch(launch) }
            .lazyListItemPosition(index)
    ) {
        ConstraintLayout(
            modifier = modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(8.dp),
        ) {
            val (logo, rocketName, missionName) = createRefs()
            createVerticalChain(rocketName, missionName, chainStyle = ChainStyle.Packed)

            AsyncImage(
                modifier = modifier
                    .constrainAs(logo) {
                        top.linkTo(parent.top)
                        start.linkTo(parent.start)
                    }
                    .size(64.dp),
                model = launch.missionPatch,
                contentDescription = launch.missionName,
                placeholder = painterResource(id = R.drawable.ic_mission_placeholder),
                error = painterResource(id = R.drawable.ic_mission_not_found),
            )
            Text(
                modifier = modifier
                    .constrainAs(rocketName) {
                        top.linkTo(parent.top)
                        start.linkTo(logo.end, 8.dp)
                        end.linkTo(parent.end, 8.dp)
                        width = Dimension.fillToConstraints
                    }
                    .testTag("rocketName"),
                text = launch.rocketName,
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                modifier = modifier
                    .constrainAs(missionName) {
                        top.linkTo(rocketName.bottom)
                        start.linkTo(rocketName.start)
                        end.linkTo(rocketName.end)
                        width = Dimension.fillToConstraints
                    }
                    .testTag("missionName"),
                text = launch.missionName,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
