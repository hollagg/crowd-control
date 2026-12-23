# Crowd Control

A RuneLite plugin that hides other players while keeping player outlines visible.

Made because previously I was manually toggling settings on for entity hider + player highlighter.

## Configuration

### Hiding

Each player group and thralls have their own hide toggle, plus a single overall 2D toggle. When **Hide 2D** is on, 2D elements such as overhead prayers are hidden for any player or thrall whose 3D model is hidden; when it is off, only 3D models are hidden.

| Option | Default | Description |
| --- | --- | --- |
| Hide 2D | Off | Also hide 2D elements (such as overhead prayers) for any hidden player or thrall |
| Hide others | On | Hides players not in one of the groups below |
| Hide friends | Off | Hides friends |
| Hide party members | Off | Hides RuneLite party members |
| Hide clan members | Off | Hides clan members |
| Hide friends chat members | Off | Hides friends chat members |
| Hide ignored players | On | Hides players on your ignore list |
| Hide local player | Off | Hides your own 3D model |
| Hide thralls | Off | Hides Arceuus thralls |

### Outline style

| Option | Default | Description |
| --- | --- | --- |
| Outline players | On | Draw player outlines. Turn off to hide players without outlining them |
| Outline thralls | Off | Draw outlines around thralls within the highlight radius |
| Outline border width | 3 | Width of player and thrall outlines |
| Outline feather | 5 | Feathering of player and thrall outlines |
| Highlight radius | 3 | Radius (in tiles) in which players and thralls are outlined |
| Highlight self | Off | Outline your own player when player outlines are enabled. If off, your hidden player is completely invisible |

You can change the individual colors of each highlight in the settings.

## License

BSD 2-Clause. See [LICENSE](LICENSE). Portions are adapted from RuneLite's Entity Hider plugin (Copyright (c) 2018, Lotto) and the Player Highlighter plugin by mezettle (Copyright (c) 2023, mezettle).
