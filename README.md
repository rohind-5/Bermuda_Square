# Bermuda Square v16

A Java 21 + JavaFX retail operations application with a cinematic glass UI, three switchable colour themes, searchable products, income trends, and local pipe-delimited storage compatible with the v15 file format.

## Requirements

- JDK 21 (or compatible newer JDK)
- Apache Maven 3.9+ on PATH
- Windows: run `run.bat` to launch, or `build.bat` to run a clean compile/test check
- Cross-platform: from this directory, run `mvn clean test` and `mvn javafx:run`

Maven downloads the JavaFX dependencies on first build, so an internet connection may be needed initially.

## First launch

The application stores data in `./data` relative to the project directory. If the account and stock files are empty, it seeds:

- Admin: `admin` / `admin123`
- Worker: `worker` / `worker123`

Change these credentials for real use. The included plain-text account format is retained for compatibility with v15, so this is a local school/project application and should not be exposed to untrusted users or networks.

## Preserving existing v15 data

1. Close v15 completely.
2. Make a backup copy of the entire v15 `data` folder.
3. Copy the contents of `Bermuda_Square_v15\data` into `Bermuda_Square_v16\data` if those files exist. Keep the filenames exactly as they are.
4. Do not overwrite any existing v16 data without a backup.
5. Launch v16 with `run.bat`.

Compatible data files include `AccDet.txt`, `billDet.txt`, `prodStock.txt`, `requests.txt`, `employees.txt`, `purchases.txt`, and `salaries.txt`.

## Included interface features

- Theme selector under **Settings**: Crimson + Cyan, Black + Crimson, and Purple + Emerald. The selected theme is remembered for the current Windows user.
- Separate login, admin, and worker wallpaper assets.
- Custom wallpaper-backed form dialogs, confirmations, and error dialogs.
- Search in inventory and point-of-sale product lookup by product name or ID. Purchase, stock adjustment, and worker request flows also accept product names or IDs.
- Income line chart aggregated by date from recorded `BILLTOTAL` rows. It represents gross sales revenue, not profit.
- Animated fade-in and a gentle glass-card glow pulse.

## Replacing wallpapers and logo

Images live in `src/main/resources/assets`. Replace a file with another image using the same filename to keep it wired into the app:

- `login-wallpaper.jpg`
- `admin-wallpaper.jpg`
- `worker-wallpaper.jpg`
- `inventory-wallpaper.jpg`
- `finance-wallpaper.jpg`
- `dialog-wallpaper.jpg`
- `error-wallpaper.jpg`
- `bermuda-logo.png`

Use 16:9 images around 1600×900 or 1920×1080 for wallpapers. If you add new image files, keep them in this assets folder and update the matching resource name in `BermudaSquareApp.java` if you want the app to use a new filename. Dialogs are custom JavaFX dialogs, not native operating-system message boxes, so their visual styling can be controlled.

## Data safety and known limitations

- This rebuild preserves the v15 file structure, but you should test against a backup copy of your real data first.
- File-backed writes are not a transactional database. Avoid forcibly closing the app while a sale or approval is being recorded.
- The income chart groups recorded bill totals by the date stored in each record. It does not calculate profit, taxes, returns, or expenses.
- The source was reviewed and syntax-checked where possible in the build environment, but JavaFX/Maven dependencies were not installed in that environment, so a full Maven compile and GUI run could not be executed here. Run `build.bat` on your Windows machine and share any exact error output for correction.
