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

## Options

```
android-starter-cli [Name] [options]
```

`Name` is your project name. It must start with a letter and can contain letters, numbers, `-` and `_`.

| Option              | What it does                         | Default              |
|---------------------|--------------------------------------|----------------------|
| `--compose`         | Creates a Jetpack Compose UI         | Used if no UI is set |
| `--xml`             | Creates XML views with ViewBinding   | Off                  |
| `--package <id>`    | Sets the package name                | `com.example.<name>` |
| `--min-sdk <level>` | Sets the minimum SDK, from 24 to 37  | `24`                 |
| `--dir <path>`      | Sets the output folder               | `./<Name>`           |
| `-h`, `--help`      | Shows help without creating anything |                      |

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
  -h, --help           Show this help
```

## What you get

|            | Compose                   | XML                           |
|------------|---------------------------|-------------------------------|
| UI         | Material 3, dynamic color | Material 3, ViewBinding       |
| Navigation | Navigation 3              | Fragments, XML nav graph      |

Both have a ViewModel with immutable state, a repository, unit tests and a minified release build.

Versions are updated by hand for now.

## Development

```bash
node bin/create.mjs MyApp --xml
npm test         # generator only, takes seconds
npm run verify   # builds both variants: unit tests, lint, debug and minified release
```

`verify` does not launch the app. After a version change, also run the minified release on a device.

### Layout

`templates/base` is shared by both variants. `templates/compose` or `templates/xml` is copied on top of it.
A layer does not build on its own: to edit in Android Studio, generate a project, change it there, then copy
the change back.

The generator replaces `com.example.template`, `TemplateApp` and `minSdk = 24`. Template files named
`gitignore` become `.gitignore`.

### Updating versions

Versions are in `templates/compose/gradle/libs.versions.toml` and `templates/xml/gradle/libs.versions.toml`.
Shared versions must be changed in both. The Gradle version is in `templates/base/gradle/wrapper`; update it by
running the `wrapper` task in a generated project and copying `gradlew`, `gradlew.bat` and `gradle/wrapper` back.

## License

[Apache 2.0](LICENSE). See [NOTICE](NOTICE) for the origin of copied files.
