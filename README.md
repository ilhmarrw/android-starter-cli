# android-starter-cli

I got tired of boilerplates going stale, so I'm building my own Android starter CLI. Kotlin, with Compose or XML.

## Usage

Needs Node 22 or newer.

### Answer questions

Run it without a project name:

```bash
npx github:ilhmarrw/android-starter-cli
```

```
Project name: MyApp
Package name (com.example.myapp): id.company.app
```

Press Enter to accept the suggested package name. If there's no suggestion, type one.
Compose is used unless you add `--xml`:

```bash
npx github:ilhmarrw/android-starter-cli --xml
```

### One line

Give a project name to create the project without questions:

```bash
npx github:ilhmarrw/android-starter-cli MyApp
npx github:ilhmarrw/android-starter-cli MyApp --xml --package id.company.app --min-sdk 26 --dir ./projects/MyApp
```

Generated projects need the Android SDK (`ANDROID_HOME`, or open them in Android Studio).

### Add-ons

Add libraries with flags:

```bash
npx github:ilhmarrw/android-starter-cli MyApp --hilt --room --retrofit
```

| Flag          | What it adds                                                   | Adds Hilt |
|---------------|----------------------------------------------------------------|-----------|
| `--hilt`      | Hilt, with the ViewModel and repository injected               |           |
| `--room`      | Room database, with the items stored locally                   | Yes       |
| `--retrofit`  | Retrofit and OkHttp, with the items loaded from an example API | Yes       |
| `--datastore` | DataStore preferences, with a launch counter                   | Yes       |
| `--coil`      | Coil image loading, with an example image                      | No        |

With `--room` and `--retrofit` together, the items load from the API into the database, and the screen shows the
database. Without a connection, it shows what's stored.

Coroutines are always included.

## Android Studio support

Each Android Studio version supports the Android Gradle plugin (AGP) only up to a certain version. The generator
finds your installed Android Studio and picks the AGP for it.

| Android Studio                 | AGP in your project                       |
|--------------------------------|-------------------------------------------|
| 2026.2.2 or newer              | 9.5                                       |
| 2025.3.2 to 2026.2.1           | 9.1.1                                     |
| Older than 2025.3.2            | 9.1.1, with a warning: it can't open it   |
| Not found                      | 9.1.1                                     |

The ranges follow Google's
[compatibility table](https://developer.android.com/build/releases/about-agp), which ships with the generator.
It doesn't check online, so update the generator to learn about newer versions.

Use `--studio` if your Android Studio isn't found, or the project is for someone with another version:

```bash
npx github:ilhmarrw/android-starter-cli MyApp --studio 2026.2.1
```

With several versions installed, the generator uses the oldest supported one.

With AGP 9.1.1, Gradle warns that it was tested only up to compile SDK 37.0. The project compiles with 37.2
because its libraries need at least 37.1.

## Options

```
android-starter-cli [Name] [options]
```

`Name` is your project name. It must start with a letter and can contain letters, numbers, `-` and `_`.

| Option               | What it does                         | Default              |
|----------------------|--------------------------------------|----------------------|
| `--compose`          | Creates a Jetpack Compose UI         | Used if no UI is set |
| `--xml`              | Creates XML views with ViewBinding   | Off                  |
| `--package <id>`     | Sets the package name                | `com.example.<name>` |
| `--min-sdk <level>`  | Sets the minimum SDK, from 24 to 37  | `24`                 |
| `--dir <path>`       | Sets the output folder               | `./<Name>`           |
| `--studio <version>` | Picks AGP for this Android Studio    | Detected             |
| `-h`, `--help`       | Shows help without creating anything |                      |
| `--hilt` and others  | See [Add-ons](#add-ons)              | Off                  |

- Use `--compose` or `--xml`, not both.
- The default package uses your project name in lowercase, without `-` or `_`.
- A package name needs at least two parts separated by dots, such as `id.company`. Each part starts
  with a lowercase letter and can contain lowercase letters, numbers and `_`. Java and Kotlin keywords,
  such as `new`, aren't allowed.
- The output folder must be new or empty. Put paths with spaces in quotes.

`com.example` is a placeholder. Change it before publishing to Google Play, which doesn't accept it.
It's easiest to set your own package when you create the project.

## Help

To see all options in your terminal:

```bash
npx github:ilhmarrw/android-starter-cli --help
```

```
Usage: android-starter-cli [Name] [options]

Run without a name to be asked for it.

  --compose            Jetpack Compose UI (default)
  --xml                XML views with ViewBinding
  --package <id>       Package name (default: com.example.<name>)
  --min-sdk <level>    Minimum SDK, 24-37 (default: 24)
  --dir <path>         Output folder (default: ./<Name>)
  --studio <version>   Your Android Studio version (default: detected)
  -h, --help           Show this help

Add-ons:
  --hilt               Hilt dependency injection
  --room               Room database (adds --hilt)
  --retrofit           Retrofit + OkHttp networking (adds --hilt)
  --datastore          DataStore preferences (adds --hilt)
  --coil               Coil image loading
```

## What you get

|            | Compose                   | XML                           |
|------------|---------------------------|-------------------------------|
| UI         | Material 3, dynamic color | Material 3, ViewBinding       |
| Navigation | Navigation 3              | Fragments, XML nav graph      |

Both have a ViewModel with immutable state, a repository, unit tests and a minified release build.

Every project is split into data / domain / presentation layers, with a `BaseViewModel` plus `ScreenHost` (Compose) or `BaseFragment` (XML).

Versions are updated by hand for now.

## Development

```bash
node bin/create.mjs MyApp --xml
npm test                         # generator only, takes seconds
npm run verify                   # 8 builds: each UI with each AGP, with no add-ons and with all of them
node scripts/verify.mjs --room   # 4 builds with only these add-ons
```

Each build runs unit tests, lint, and a debug and a minified release build.

`verify` does not launch the app. After a version change, also run the minified release on a device.

### Layout

`templates/base` is shared by both variants. `templates/compose` or `templates/xml` is copied on top of it.
A layer does not build on its own: to edit in Android Studio, generate a project, change it there, then copy
the change back.

The generator replaces `com.example.template`, `TemplateApp` and `minSdk = 24`, and the `agp` version for an
older Android Studio. Template files named `gitignore` become `.gitignore`.

### Updating versions

Versions are in `templates/compose/gradle/libs.versions.toml` and `templates/xml/gradle/libs.versions.toml`.
Shared versions must be changed in both. The Gradle version is in `templates/base/gradle/wrapper`; update it by
running the `wrapper` task in a generated project and copying `gradlew`, `gradlew.bat` and `gradle/wrapper` back.

The templates hold the newest AGP. `bin/studio.mjs` records which Android Studio it needs, and the older AGP used
for earlier versions. When AGP moves to a new minor version, `npm test` fails until `NEWEST` is updated from
Google's table. Move to it only after a stable Android Studio supports it.

## License

[Apache 2.0](LICENSE). See [NOTICE](NOTICE) for the origin of copied files.
