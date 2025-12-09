package rs.lfdesigns.tripcalculator

import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.MergeComponent
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn
import kotlin.reflect.KClass

@SingleIn(AppScope::class)
@MergeComponent(AppScope::class)
abstract class IosAppComponent()

@MergeComponent.CreateComponent
expect fun KClass<IosAppComponent>.createComponent(): IosAppComponent
