This is a Kotlin Multiplatform project targeting Android, iOS.

## Project handoff and the `shared` repository

The `shared` directory is a Git submodule with its own history and remote:
https://github.com/Niko-Proud/shared.git. The outer repository records the exact
shared commit to use; [`.gitmodules`](.gitmodules) supplies the path and clone URL.
Team members need access to both repositories.

### First-time setup (recommended)

Clone the application and its submodule together:

```bash
git clone --recurse-submodules https://github.com/Niko-Proud/CampusCompass.git CampusCompass
cd CampusCompass
git submodule status
```

These instructions require an outer branch containing the committed `.gitmodules`
file. To clone a particular handoff branch, add `--branch <outer-branch>` to
the clone command. Replace angle-bracket placeholders with actual names.

### Existing clones and switching branches

If you cloned without `--recurse-submodules`, initialize shared from the outer root:

```bash
git submodule update --init --recursive
```

Before switching or updating an existing checkout, check `git status` and
`git -C shared status`. Commit or stash pending work separately in each repository.
Then select the outer branch and update shared to the commit it records:

```bash
git switch <outer-branch>
git submodule sync --recursive
git submodule update --init --recursive
git submodule status
```

Run the sync/update commands again after pulling changes to the outer repository.
Sync refreshes the locally configured URL from `.gitmodules`; update checks out
the pinned commit. Avoid `--remote` when reproducing a handoff: it follows a remote
branch instead of the recorded commit.

A leading space in `git submodule status` means the checkout matches the index;
`-` means uninitialized, `+` means a different commit, and `U` means a conflict.
Use `git -C shared status` to check for uncommitted inner changes as well.
Detached HEAD inside shared is normal after a submodule update.

If cloning reports "Repository not found", check team permissions and the URL
with the repository owner. If the pinned commit is unavailable, the maintainer
must publish a shared branch containing it. The outer repository stores only
the shared commit reference, not its source files or history.

### Starting development in both repositories

After updating to the pinned version, create a shared branch before making commits:

```bash
git -C shared switch -c <new-shared-branch>
```

Branches are independent in the two repositories, even when their names match.
For an existing shared branch, use `git -C shared switch <existing-shared-branch>`
and inspect the resulting shared-reference difference in the outer repository.
The navigation work uses `production/niko/navigation-functionality` in both.

Review and stage the intended shared files, then commit and push shared before
publishing the updated outer reference:

```bash
git -C shared add <paths-relative-to-shared>
git -C shared commit -m "Describe the shared-module changes"
git -C shared push -u origin <shared-branch>
git add shared
git commit -m "Update shared module reference"
git push -u origin <outer-branch>
```

Publishing shared first ensures the next team can download the referenced commit.
Changes to `.gitmodules` belong in an outer-repository commit too.

Git's submodule configuration is documented in the
[Git submodule manual](https://git-scm.com/docs/git-submodule) and
[`.gitmodules` reference](https://git-scm.com/docs/gitmodules).

### Optional: clone the two repositories separately

This is useful for older outer commits that lack `.gitmodules`, or when you want
to obtain the repositories independently. From a new checkout:

```bash
git clone https://github.com/Niko-Proud/CampusCompass.git CampusCompass
cd CampusCompass
git switch <outer-branch>
git clone https://github.com/Niko-Proud/shared.git shared
git -C shared rev-parse --show-toplevel
git -C shared remote get-url origin
git ls-tree HEAD shared
```

Git can clone into an empty shared directory. If shared already contains files,
inspect the existing checkout before proceeding. The reported inner root must
end in `CampusCompass/shared`, and its remote should be the shared URL above.
A status check alone is insufficient because Git can walk up to the outer
repository if the inner repository is missing.

The tree output is `160000 commit <commit-id> shared`. Copy that ID and check out
the recorded version:

```bash
git -C shared fetch origin
git -C shared switch --detach <commit-id>
git -C shared rev-parse HEAD
git diff HEAD -- shared
```

The inner HEAD must equal the recorded commit, and the diff should be empty.
Matching branch names alone do not guarantee matching source versions. On branches
with `.gitmodules`, the standard sync/update commands above also work with this
separately cloned repository.

If the remote is unavailable, a maintainer can supply their complete inner Git
repository as a local clone source:

```bash
git clone --no-local "<path-to-maintainer-checkout>/shared" shared
```

Use this in place of the shared remote clone, then perform the same pinned-commit
checkout. It copies committed history only; the maintainer must commit intended
handoff changes first. Its origin is initially a local path. Once the team remote
is accessible, configure it with:

```bash
git -C shared remote set-url origin https://github.com/Niko-Proud/shared.git
```

Copying only source files does not provide the Git history needed for this workflow.

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/shared](./shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
    folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :shared:testAndroidHostTest`
- iOS tests: `./gradlew :shared:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
