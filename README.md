<h1 align="center">Moneyfikasi</h1>

<div align="center">
  <img alt="Moneyfikasi logo" src="images/logo.png" height="80px">
</div>

Moneyfikasi is an Android app for tracking personal or small business money: record income and
expenses, keep several wallets, and see where the money goes. It works offline.

This version continues the [original Moneyfikasi](https://github.com/fatkhurhmn/moneyfikasi) by
**Fatkhu Rohman**. See [Credits](#credits).

## Screenshots

| Transactions | Statistic | Wallets | Categories |
|---|---|---|---|
| ![Transactions list](images/img1.png) | ![Statistic with a pie chart](images/img2.png) | ![Wallets](images/img3.png) | ![Categories](images/img4.png) |

The screenshots are from the original version, so they don't show recurring transactions.

## Features

### Added in this version

- **Recurring transactions.** Set up a salary or a loan installment once, and the app records it
  every month. A loan stops after its last payment and shows its progress on the way, such as
  "4 of 12 paid". You can pause, resume or delete an item at any time.
- **Transfers.** Move money from one wallet to another in one entry, with an optional admin fee. Only the
  fee counts as an expense.
- **Debts.** Record money you borrowed or lent, with part payments and an optional due date, and see
  what is left. Wallet balances change, but it never counts as income or an expense. Open it from
  Settings.
- **Scheduled payments.** Upcoming payments appear in the transactions list, marked "Scheduled". They count
  in the period's income and expense totals, with the scheduled part shown separately. Wallet
  balances change only when a payment is really recorded.
- **Bill reminders.** Get a notification before a bill or installment is due, with a warning when the
  wallet doesn't have enough. Turn it on in Settings.
- **Spending patterns.** See this month next to your usual spending, what changed most, and your
  spending by month and by weekday. Open it from Statistic.
- **Quick sort.** Put the newest, oldest or largest transactions first with one tap.
- **One add form.** A single add button opens one form with Income, Expense and Transfer tabs. Tick "Repeat
  every month" to make an income or expense recurring.
- **Light and dark theme.** Follow the phone, or pick one in Settings.
- **Signed releases.** Pushing a version tag builds, checks and publishes a signed APK.

### From the original app

- **Transactions.** Record income and expenses by wallet and category, and view them by day, week,
  month, year or custom range. Save a transaction's detail to the gallery as an image.
- **Statistic.** See totals and a pie chart by category, then open a category for its details.
- **Wallets.** Keep a separate balance for each wallet, and hide the total balance when you want.
- **Categories.** Create your own income and expense categories, with icons and colors.
- **Search.** Find transactions by their note.
- **Backup and restore.** Copy all your data to a folder you choose, and restore it later.

## Install

Download the APK from [Releases](https://github.com/radiaku/moneyfikasi/releases) and open it on a
phone with Android 7.0 or newer.

## Tech stack

| Area | Used |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Architecture | MVI, multi-module, packaged by domain |
| Dependency injection | Hilt |
| Async | Kotlin Coroutines and Flow |
| Storage | Room, DataStore |
| Background work | WorkManager |
| Dates | ThreeTenABP |
| Charts | MPAndroidChart |
| Saving a screen as an image | Capturable |
| Releases | GitHub Actions |

## Project structure

```
app/                 application, main activity, root navigation
feature/             one module per screen area
  transaction/  recurring/  debt/  statistic/  search/
  wallet/  category/  settings/  backup_restore/
shared/
  domain/            models, rules and use cases, one package per domain
  data/              Room, repositories and the recurring payments worker
  common-ui/         shared composables and theme
  navigation/        routes and bottom bar
  resource/          strings, drawables, fonts
  utils/             formatting and date helpers
```

Features don't depend on each other. They use the use cases in `shared/domain`, and `shared/data`
implements its interfaces.

## Build

You need JDK 17 and the Android SDK (API 34).

```bash
git clone https://github.com/radiaku/moneyfikasi.git
cd moneyfikasi
bash ./gradlew :app:assembleDebug   # APK in app/build/outputs/apk/debug/
bash ./gradlew build                # everything, with lint and unit tests
```

You can also open the project in Android Studio and run it from there.

### Release

Push a version tag that is higher than the last one:

```bash
git tag -a v1.2.0 -m "Moneyfikasi 1.2.0"
git push origin v1.2.0
```

The [release workflow](.github/workflows/release.yml) runs the build and its checks, signs the APK
and publishes it under Releases. The signing key comes from repository secrets.

## Contributing

1. Create a branch from `main`: `git checkout -b features/your-feature`.
2. Make the change, and check that `bash ./gradlew build` passes.
3. Open a pull request to `main`.

## Credits

Moneyfikasi was created by **Fatkhu Rohman** ([@fatkhurhmn](https://github.com/fatkhurhmn)), who
designed and built the original app, including its logo and screenshots. The original project is
still being developed at [fatkhurhmn/moneyfikasi](https://github.com/fatkhurhmn/moneyfikasi).

This repository started from the original as it was in July 2025 and keeps its commit history up to
then. Later work on the original isn't included here.

Since December 2026, this version has been developed by [@radiaku](https://github.com/radiaku).
