# Accounts are stored locally on the device

The app has no backend, so Accounts are registered and checked entirely on the device: the list of
Accounts and the logged-in email live in DataStore, and logging in compares against that list. Each
password is stored only as a SHA-256 hash with a per-Account random salt, never as the original
text. Accounts therefore do not sync between devices, and moving to a server later means Accounts
already created on devices cannot be migrated automatically. Cart and Wishlist stay tied to the
device, not the Account.
