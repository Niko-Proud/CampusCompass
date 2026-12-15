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

### Move both repositories to team-owned forks

The outer app and `shared` need separate forks. Start from a checkout with
committed or stashed work in **both** repositories, and check out the outer
branch and shared branch the team will continue. On GitHub, fork
`Niko-Proud/shared` and `Niko-Proud/CampusCompass` into the next team's account
or organization. Make sure the team can access both. Include the handoff branches
when creating the forks, or push those branches in the steps below; GitHub's
"Copy the DEFAULT branch only" option omits other branches. Replace every
angle-bracket placeholder before running these commands. See
[GitHub's fork instructions](https://docs.github.com/en/pull-requests/how-tos/work-with-forks/fork-a-repo).

In the existing clone, keep the original repositories as `upstream` and make
the team forks the new `origin` remotes:

```bash
git -C shared remote rename origin upstream
git -C shared remote add origin https://github.com/<team-owner>/shared.git
git remote rename origin upstream
git remote add origin https://github.com/<team-owner>/CampusCompass.git
git -C shared remote -v
git remote -v
```

Work on a named branch in `shared` (create one first if its HEAD is detached).
Commit any shared changes the team needs, then push the branch containing the
commit the outer repository will pin.
Then change the committed submodule URL and publish the outer branch:

```bash
git -C shared push -u origin <shared-branch>
git submodule set-url shared https://github.com/<team-owner>/shared.git
git -C shared remote get-url origin
git add .gitmodules shared
git commit -m "Point shared to team fork"
git push -u origin <outer-branch>
```

`git submodule set-url` updates `.gitmodules` and synchronizes the local
submodule URL. Confirm the shared `origin` printed above is the team fork. If
the shared commit changes later, push it to the shared fork before committing
and pushing the new `shared` reference in the outer fork. This order keeps the
pinned commit available to everyone cloning the app.

Verify from a fresh directory after both pushes:

```bash
git clone --branch <outer-branch> --recurse-submodules https://github.com/<team-owner>/CampusCompass.git CampusCompass-team-check
git -C CampusCompass-team-check submodule status
git -C CampusCompass-team-check/shared remote get-url origin
```

The submodule status should have no leading `-`, `+`, or `U`, and its `origin`
should be the team's shared fork. Set collaborators and branch rules in **both**
forks; changing Git remotes does not configure GitHub access or rules. A fork
can have its own branch rules, but upstream push rules may still apply across
its fork network. If the team needs policy fully independent of the original
owner, create two new repositories instead of GitHub forks and use their URLs
in the same remote and submodule steps. Push any other branches and tags the
team needs to retain. See GitHub's
[repository ruleset guidance](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-rulesets/creating-rulesets-for-a-repository).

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

- Android device tests (with an emulator or device running): `./gradlew :shared:connectedAndroidDeviceTest`
- iOS simulator tests (on macOS): `./gradlew :shared:iosSimulatorArm64Test`

### Suggested next work

These are handoff ideas, not features the current app already provides:

- [ ] Move the campus catalog from local seed data to a hosted database. Plan
  how existing resources, aliases, maps, markers, and campus IDs will be
  imported and updated without losing their relationships.
- [ ] Put an authenticated API between the app and that database. Fetch
  resources for the selected campus through the API, and decide what the app
  should cache for poor or absent connectivity.
- [ ] Add OAuth sign-in through supported campus identity providers. Link the
  signed-in account to the app's user record so saved schedules belong to the
  right student.
- [ ] Require a verified email from a supported `.edu` school domain at sign-in;
  reject unverified addresses and unknown domains. Use the verified domain to
  identify the student's institution, then have the API return only resources
  for their chosen campus. When one school domain covers several campuses, let
  the student choose among those campuses and enforce that choice on the server.
- [ ] Build a schedule view around the existing Schedule table. Let students add,
  edit, and remove resource visits, save them, and see their own schedule when
  they return.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
