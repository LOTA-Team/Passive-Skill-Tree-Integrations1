# Lota Guide PST Compat (MDK Layout)

This MDK project contains the compatibility mod source in standard Forge layout.

## Required local dependencies

Place these jars into `libs/`:

- `PassiveSkillTree-1.20.1-BETA.jar`
- `lotaguide-1.0.0.jar`

The build file already references those exact file names.

## Build

```bash
./gradlew build
```

## Skill guide links

Create files under:

`src/main/resources/data/lotaguide_pst_compat/skill_guides/*.json`

You can start from:

- `src/main/resources/data/lotaguide_pst_compat/skill_guides/example.json`
