plugins {
    alias(libs.plugins.multiplatform) apply false
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.compose) apply false
    alias(libs.plugins.composeCompiler) apply false
}

tasks.register<Sync>("prepareNotices") {
    from("../LICENSE", "../NOTICE.txt", "../THIRD-PARTY-NOTICES.txt")
    rename("^LICENSE$", "LICENSE.txt")
    into(layout.buildDirectory.dir("notices"))
}
