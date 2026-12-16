# Bundled fonts

- Noto Sans SC (`res/font/noto_sans_sc.ttf`) — Copyright Google LLC / Adobe, SIL Open Font License 1.1.
  Source: https://github.com/google/fonts/tree/main/ofl/notosanssc
  Modified for this app: subset to the GB2312 character set plus every character used by the
  app UI and common Latin / punctuation ranges (about 8.4k code points, 4.2 MB instead of the
  17.8 MB full variable font). All app UI characters and GB2312 characters are covered; rare
  characters outside the subset fall back to the system font. The variable `wght` axis is kept.
- Nunito (`res/font/nunito.ttf`) — Copyright The Nunito Project Authors, SIL Open Font License 1.1.
  Source: https://github.com/google/fonts/tree/main/ofl/nunito

Full license texts are in this folder as `NotoSansSC-OFL.txt` and `Nunito-OFL.txt`.
