plugins {
  alias(libs.plugins.android.application) apply false
  // @retrofit
  alias(libs.plugins.kotlin.serialization) apply false
  // @end
  // @hilt
  alias(libs.plugins.ksp) apply false
  alias(libs.plugins.hilt) apply false
  // @end
}
