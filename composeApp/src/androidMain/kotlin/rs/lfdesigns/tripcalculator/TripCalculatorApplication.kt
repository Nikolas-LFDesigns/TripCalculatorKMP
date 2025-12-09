package rs.lfdesigns.tripcalculator

import android.app.Application

class TripCalculatorApplication : Application(), AppComponentProvider {
    override val component: AndroidAppComponent by lazy(LazyThreadSafetyMode.NONE) {
        AndroidAppComponent::class.create(applicationContext)
    }
}
