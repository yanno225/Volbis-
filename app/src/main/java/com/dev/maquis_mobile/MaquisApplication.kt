package com.dev.maquis_mobile

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MaquisApplication : Application() {
    // Tout est géré par Hilt maintenant - pas besoin de créer manuellement la base ou le repository
    // Les ViewModels et autres composants recevront automatiquement les bonnes instances via injection
}
