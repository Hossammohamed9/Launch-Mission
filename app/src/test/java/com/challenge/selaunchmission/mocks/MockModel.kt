package com.challenge.selaunchmission.mocks

import com.challenge.selaunchmission.GetLaunchInfoQuery
import com.challenge.selaunchmission.GetLaunchesQuery
import com.challenge.selaunchmission.domain.models.Launch
import com.challenge.selaunchmission.domain.models.LaunchResult
import com.challenge.selaunchmission.domain.models.LaunchSnippet
import com.challenge.selaunchmission.domain.models.Mission
import com.challenge.selaunchmission.domain.models.Rocket

object MockModel {
    val firstLaunch: LaunchSnippet = LaunchSnippet(
        id = "110",
        missionName = "CRS-21",
        missionPatch = "https://imgur.com/E7fjUBD.png",
        rocketName = "Falcon 9"
    )

    val secondLaunch: LaunchSnippet = LaunchSnippet(
        id = "109",
        missionName = "Starlink-15 (v1.0)",
        missionPatch = "https://images2.imgbox.com/d2/3b/bQaWiil0_o.png",
        rocketName = "Falcon 9"
    )

    val thirdLaunch: LaunchSnippet = LaunchSnippet(
        id = "108",
        missionName = "Sentinel-6 Michael Freilich",
        missionPatch = "",
        rocketName = "Falcon 9"
    )

    val fourthLaunch: LaunchSnippet = LaunchSnippet(
        id = "107",
        missionName = "Sentinel-4",
        missionPatch = "",
        rocketName = "Falcon 9"
    )

    val firstLaunchInfo: Launch = Launch(
        id = "110",
        site = "KSC LC 39A",
        mission = Mission(
            name = "CRS-21",
            missionPatch = "https://imgur.com/E7fjUBD.png"
        ),
        rocket = Rocket(
            id = "falcon9",
            name = "Falcon 9",
            type = "FT",
        ),
    )

    val firstLaunchGetLaunches = GetLaunchesQuery.Launch(
        id = "110",
        mission = GetLaunchesQuery.Mission(
            name = "CRS-21",
            missionPatch = "https://imgur.com/E7fjUBD.png",
        ),
        rocket = GetLaunchesQuery.Rocket(
            name = "Falcon 9",
        ),
    )

    val secondLaunchGetLaunches = GetLaunchesQuery.Launch(
        id = "109",
        mission = GetLaunchesQuery.Mission(
            name = "Starlink-15 (v1.0)",
            missionPatch = "https://images2.imgbox.com/d2/3b/bQaWiil0_o.png",
        ),
        rocket = GetLaunchesQuery.Rocket(
            name = "Falcon 9",
        ),
    )

    val firstGetLaunchInfo = GetLaunchInfoQuery.Launch(
        id = "110",
        mission = GetLaunchInfoQuery.Mission(
            name = "CRS-21",
            missionPatch = "https://imgur.com/E7fjUBD.png",
        ),
        rocket = GetLaunchInfoQuery.Rocket(
            name = "Falcon 9",
            id = "falcon9",
            type = "FT",
        ),
        site = "KSC LC 39A",
    )

    val firstLaunchesGetLaunches = GetLaunchesQuery.Launches(
        launches = listOf(
            firstLaunchGetLaunches,
            secondLaunchGetLaunches,
        ),
        hasMore = true,
        cursor = "100100"
    )

    val firstLaunchResult = LaunchResult(
        launches = listOf(
            firstLaunch,
            secondLaunch,
        ),
        canLoadMore = true,
        cursor = "100100"
    )

    val secondLaunchResult = LaunchResult(
        launches = listOf(
            thirdLaunch,
            fourthLaunch,
        ),
        canLoadMore = false,
        cursor = "200200"
    )
}
