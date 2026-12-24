# Sudoku

One Sudoku a day for the Light Phone III, and then it's done until tomorrow.

<p align="center">
  <img src="screenshots/puzzle.png" width="240" alt="Friday's puzzle, with no mistakes so far">
  <img src="screenshots/notes.png" width="240" alt="Notes mode, with 2, 4 and 7 pencilled into a cell">
</p>

- The same puzzle for everyone on a given day, generated on the phone from the date. Easy on Monday, hardest on Sunday. Every puzzle has exactly one solution.
- A wrong number is crossed out and the phone buzzes twice (if haptics are on in LightOS settings). Three mistakes and the puzzle is over for the day. Correct numbers lock in place.
- Notes mode for pencil marks, erase, and up to 3 undos per game. Undo takes back a move, not a mistake. Time and streak are shown only once you've solved it.

## Privacy

No account, no tracking, no analytics, no ads, and no network access. The only permission is vibration, for the mistake buzz. Puzzles are generated on the phone, and your progress, streak and best time stay on the phone.

## License

MIT, see `LICENSE`.

## Build

This repo holds only the `tool/` module. Copy it into a checkout of [light-sdk](https://github.com/lightphone/light-sdk), replacing its `tool/`, then:

```sh
./gradlew :tool:testDebugUnitTest :tool:assembleRelease
```

---

More tools for the Light Phone III: [lp3.sevgjan.dev](https://lp3.sevgjan.dev)
