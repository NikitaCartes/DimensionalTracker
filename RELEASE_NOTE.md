### Release notes:
##### Fixed
- Dimension teams are namespace-aware (`mymod:arena` -> `dimTracker.mymod_arena`), two mods with the same path no longer share a team
- Placeholders no longer read the player dimension off-thread (Fabric)

##### Changed
- Deleted teams are recreated on demand with default colors; an admin's manual `/team modify` color is no longer overwritten

---

### Full Changelog:
https://github.com/NikitaCartes/DimensionalTracker/releases