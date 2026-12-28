# Copyright (C) 2015 The Android Open Source Project
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

# CoordinatorLayout resolves the behaviors of its child components with reflection, so keep
# Behavior constructors only when the corresponding reflective path is reachable. This mirrors
# the conditional rules in the AndroidX CoordinatorLayout library and lets R8 strip unused
# Behavior implementations in apps that never use CoordinatorLayout.
#
# Prevent R8 from vertically merging or removing Behavior when re-applying the conditional rules
# below to indirect subclasses (b/337905171).
# Allows shrinking and obfuscation so unused Behavior code still shrinks completely.
-keep,allowobfuscation,allowshrinking class androidx.coordinatorlayout.widget.CoordinatorLayout$Behavior

# The app:layout_behavior XML attribute is resolved by class name with Class.forName() and the
# (Context, AttributeSet) constructor.
-if class androidx.coordinatorlayout.widget.CoordinatorLayout {
    *** parseBehavior(...);
}
-keep public class * extends androidx.coordinatorlayout.widget.CoordinatorLayout$Behavior {
    public <init>(android.content.Context, android.util.AttributeSet);
}

# The deprecated @DefaultBehavior annotation is resolved through its Class value and the no-arg
# constructor, so the class name itself may be obfuscated.
-if class androidx.coordinatorlayout.widget.CoordinatorLayout {
    *** getResolvedLayoutParams(...);
}
-keep,allowobfuscation public class * extends androidx.coordinatorlayout.widget.CoordinatorLayout$Behavior {
    public <init>();
}

# Make sure we keep annotations for CoordinatorLayout's DefaultBehavior
-keepattributes RuntimeVisible*Annotation*
