# android-starter-cli

I got tired of boilerplates going stale, so I'm building my own Android starter CLI. Kotlin, with Compose or XML.

## Usage

Needs Node 22 or newer.

```bash
npx github:ilhmarrw/android-starter-cli MyShop --compose
npx github:ilhmarrw/android-starter-cli MyShop --xml --package id.company.shop --min-sdk 26
npx github:ilhmarrw/android-starter-cli --help
```

Generated projects need the Android SDK (`ANDROID_HOME`, or open them in Android Studio).

## What you get

|            | Compose                   | XML                           |
|------------|---------------------------|-------------------------------|
| UI         | Material 3, dynamic color | Material 3, ViewBinding       |
| Navigation | Navigation 3              | Fragments, XML nav graph      |

Both have a ViewModel with immutable state, a repository, unit tests and a minified release build.

Versions are updated by hand for now.

## Development

```bash
node bin/create.mjs MyShop --xml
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
