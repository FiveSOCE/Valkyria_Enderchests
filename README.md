# ValkyriaEnderchests

Ten independent rank-based ender chests with 54 storage slots each.

## Downloads and compatibility

| Server target | Java | Final JAR name | Download |
| --- | --- | --- | --- | --- |
| Paper 1.21.11–26.3 | Java 21 baseline; 26.3 requires Java 25 | `ValkyriaEnderchests_1.21.11-26.3.jar` | [Download modern JAR](https://github.com/FiveSOCE/Valkyria_Enderchests/releases/download/valkyria-modern-1.21.11-26.3/ValkyriaEnderchests_1.21.11-26.3.jar) |

**Build status:** Modern build passed ([CI run 47092868401](https://github.com/FiveSOCE/Valkyria_Enderchests/actions/runs/47092868401)), source `57cb3ec`. Published JAR SHA-256: `e35bad32ec2918f31eeb9c111e5ccbbec69f1e38cea4e92a59a6204841328a41`. Live integration testing remains outstanding.

[Build status](https://github.com/FiveSOCE/Valkyria_enderchests/actions) · [Releases](https://github.com/FiveSOCE/Valkyria_enderchests/releases)

## Dependencies and installation

Paper and matching Java required. LuckPerms recommended. ValkyriaSeasons optional for ordinary gameplay but required for coordinated seasonal resets. Disable EssentialsX competing enderchest commands; this plugin intercepts common player command labels. Native vanilla ender chest storage is not imported or reset by this module. Disable competing plugin access to vanilla storage.

## Permissions and commands

| Command | Permission | Description |
| --- | --- | --- |
| /ec | valkyriaenderchests.use | Open ten-chest selector |
| /ec 1 through /ec 10 | valkyriaenderchests.use | Open specified unlocked chest |

Aliases: /enderchest and /echest. Physical vanilla ender chest blocks open the selector by default (configurable).

| Rank | Chests | Storage slots | Permission |
| --- | ---: | ---: | --- |
| Hestia | 1 | 54 | valkyriaenderchests.limit.1 |
| Hermes | 2 | 108 | valkyriaenderchests.limit.2 |
| Demeter | 3 | 162 | valkyriaenderchests.limit.3 |
| Artemis | 4 | 216 | valkyriaenderchests.limit.4 |
| Apollo | 5 | 270 | valkyriaenderchests.limit.5 |
| Ares | 6 | 324 | valkyriaenderchests.limit.6 |
| Athena | 7 | 378 | valkyriaenderchests.limit.7 |
| Poseidon | 8 | 432 | valkyriaenderchests.limit.8 |
| Zeus | 10 | 540 | valkyriaenderchests.limit.10 |

Highest permission wins. Rank reduction locks inaccessible chests without deleting contents.

## Storage and Seasons

UUID-keyed storage in enderchests.yml. Save after inventory interactions, on close, logout and shutdown. Atomic file replacement; save failure locks access. Player inventory and plugin storage are separate persistence systems, so abrupt crash duplication/loss testing remains required.

The public narrow reset bridge accepts ENDER_CHESTS only, requires no online players or open sessions, clears stored chest contents and records the ended season ID. Rank permissions, config and ResetVault are unaffected. The Seasons build must support this bridge. Vanilla ender chest contents must be handled separately by the player-data reset integration.

## Testing status

Initial implementation, no live server testing yet. Check command conflicts, physical block interactions, rank changes, inventory transaction recovery and full season transitions before production use.

## Seasons integration verification (modern build)

Physical Enderchest blocks open the selector by default; all custom chest contents reset while permissions and configuration remain.

Use only on a disposable staging server until full integration testing passes.
