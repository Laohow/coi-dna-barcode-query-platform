# Copy this file to local-config.ps1 and fill in values for your own computer.
# local-config.ps1 is ignored by Git and must never be committed.

$env:DB_URL = "jdbc:mysql://localhost:3306/coi_database?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "replace-with-your-local-password"
