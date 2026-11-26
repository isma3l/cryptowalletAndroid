# Coinly

Coinly is an Android app for keeping an eye on a crypto wallet and practicing trades without risking real money. You paste a public Ethereum address and see its balances and transfers, or you open the demo account and buy and sell BTC, ETH and USDC with 10,000 fake dollars.

It's a **viewer, not a wallet**. The app never asks for, creates or stores private keys, so there's nothing in it that can move funds.

I'm building it as a portfolio project, so I care more about the architecture, the tests and the details than about piling up features.

## Screens

| Login | Home (empty) | Add wallet |
|---|---|---|
| ![Login](docs/design/01-login.png) | ![Home empty](docs/design/02-home-empty.png) | ![Add wallet](docs/design/03-add-wallet-sheet.png) |

| Home | Coin detail | Buy / Sell |
|---|---|---|
| ![Home](docs/design/04-home.png) | ![Coin detail](docs/design/05-coin-detail.png) | ![Buy and sell](docs/design/06-buy-sell.png) |

These are the design mockups I built the screens from.

What works right now:

- **Login** with Google or Facebook (faked for now, see the build variants below).
- **Home** with a live markets list (price, 24h change and a small sparkline for each coin).
- **Add a wallet** by pasting an address. It checks that it's a valid `0x` address before saving it. If you'd rather not, there's a demo account one tap away.
- **Portfolio**: total balance, daily change, a card per asset and your latest activity. Read-only wallets don't show Buy or Sell, since you can't trade with them.
- **Coin detail** with a price chart drawn by hand on a Compose `Canvas` (no chart library). You can drag to see the price at any point and switch between 1D, 1W, 1M, 1Y and All. It also shows your position: holdings, average buy price and profit/loss.
- **Buy / Sell** with a custom keypad, amounts in USD or crypto, 25/50/75/Max shortcuts and a 0.1% fee. You can't spend more cash than you have or sell more than you own, and the price is checked again right before the order is saved.

## Tech stack

- Kotlin, Jetpack Compose and Material 3 (dark theme only, no XML layouts)
- Hilt for dependency injection
- Room for local data
- Coroutines and Flow
- Navigation Compose
- kotlinx.serialization, plus Retrofit and OkHttp for the network side
- JUnit, MockK and Turbine for tests

minSdk 26, compileSdk 37.

## How it's organized

It's a single module (`:app`) split by layers, Clean Architecture style:

```
core/          design system, formatting, shared helpers
domain/        models, repository interfaces, use cases
data/          repository implementations, Room, remote data sources, mappers
presentation/  one package per screen + navigation
```

Each screen follows MVVM with a one-way data flow. The ViewModel exposes a single `UiState` as a `StateFlow`, gets user actions as `UiEvent`s and sends one-off things like navigation or snackbars as `UiEffect`s.

The data path is always the same: ViewModel → use case → repository interface (domain) → repository implementation (data) → remote and local data sources.

A couple of decisions worth mentioning:

- **Room is the single source of truth.** The UI only reads from the database, and the repository refreshes it from the network when it can. So the app still shows something when you're offline.
- **The UI never sees wei or hex.** Blockchain values come in as hex strings in wei (10^18 per ETH, 10^6 per USDC). The mappers in `data/mapper` turn them into proper decimals, so nothing above the data layer has to deal with that.
- **The DTOs follow the real Alchemy responses** (`eth_getBalance`, `alchemy_getTokenBalances`, `alchemy_getAssetTransfers`), so the real data source can drop in later without touching the rest.
- **Prices are a `Flow` from start to finish.** In the mock variant they come from a random walk around base prices, and later they'll come from a WebSocket. Both sit behind the same interface.

## Build variants

There are two product flavors:

- **`mock`**: everything runs offline. Login is fake, wallet data comes from JSON fixtures in `app/src/mock/assets/fixtures/` and prices move by themselves once a second. No API keys or accounts needed. This is the one to try.
- **`sepolia`**: it will read real data from the Sepolia testnet (Alchemy for balances and transfers, Binance for live prices, Firebase for login). **Not implemented yet**: for now it only has the skeleton classes, so it compiles.

Each flavor has its own Hilt module that binds the remote data sources. ViewModels, use cases and repositories are shared and don't know which variant they're running in.

## Running it

Open the project in Android Studio, pick the `mockDebug` build variant and hit run. From the command line:

```bash
./gradlew assembleMockDebug        # build
./gradlew testMockDebugUnitTest    # unit tests
./gradlew lintMockDebug            # lint
```

For the `sepolia` flavor (once it's done), copy `local.properties.example` to `local.properties` and fill in your keys. API keys never go into the code.

## Tests

There are 153 unit tests covering every use case and ViewModel, plus the parts that are easy to get wrong: wei and decimal conversion, order validation and the repository cache.

## What's next

- Finish the `sepolia` flavor: Alchemy, the Binance WebSocket and Firebase Auth
- Connect MetaMask through WalletConnect (the option is already in the sheet, marked as "Soon")
- The Markets, Activity and Profile tabs (they show in the bottom bar but are disabled for now)
- Swap
- An iOS version
