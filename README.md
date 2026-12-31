# FPS Text HUD

Shows your FPS as plain text on the screen, without opening F3. Press **Right Shift**, drag the text to where you want it, and you are done. No extra config library is needed.

## Features

- **Move it with the mouse.** Drag to place, scroll to resize, snap to the center, or pick one of 9 fixed spots.
- **6 ready-made designs** you can switch with one button.
- **Your own text** with placeholders and several lines.
- **Colors:** any fixed color, red/yellow/green depending on your FPS, or rainbow.
- **Background and border** with their own color, opacity and padding.
- **More numbers:** average, minimum, maximum, 1% low and frame time, plus an optional frame time graph.
- **Shows only when needed:** hide it with F3 open, or show it only below a chosen FPS value.
- **3 profiles**, switchable in the menu or with a key.
- English and German.

## Keys

| Key | Action |
|---|---|
| K | Show or hide the text |
| Right Shift | Open the settings |
| not set | Next profile |

You can change all of them in the Controls menu.

## Placeholders

| Placeholder | Shows |
|---|---|
| `%fps%` | current FPS |
| `%avg%` `%min%` `%max%` | average, lowest and highest FPS |
| `%low%` | 1% low |
| `%ms%` | time of the last frame in ms |
| `%ram%` | used memory in percent |
| `%time%` | clock |
| `%x%` `%y%` `%z%` | your position |

`|` starts a new line. Example: `%fps% FPS | 1% low: %low%`

## Requirements

- Minecraft Java Edition 26.3 or 26.4
- Fabric Loader and Fabric API
- Mod Menu is optional

Client side only. The server does not need it.

## Use of AI

The code, icon, banner and texts of this mod were made with the help of generative AI (Claude). The banner is an illustration, not a screenshot.
