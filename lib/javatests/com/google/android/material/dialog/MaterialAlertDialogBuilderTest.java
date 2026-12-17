/*
 * Copyright 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.android.material.dialog;

import com.google.android.material.test.R;

import static com.google.common.truth.Truth.assertThat;

import android.graphics.Rect;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowLooper;

/** Tests for dialog background insets set up by {@link MaterialAlertDialogBuilder}. */
@RunWith(RobolectricTestRunner.class)
public class MaterialAlertDialogBuilderTest {

  private static final String PORTRAIT_MDPI = "ldltr-w360dp-h748dp-port-mdpi";
  private static final String PORTRAIT_RTL_MDPI = "ar-rXB-ldrtl-w360dp-h748dp-port-mdpi";

  @Test
  public void noOverrides_ltrAndRtl_appliesThemeInsets() {
    assertPadding(showDialog(PORTRAIT_MDPI), 24, 80, 24, 80);
    assertPadding(showDialog(PORTRAIT_RTL_MDPI), 24, 80, 24, 80);
  }

  @Test
  public void explicitInsets_ltr_mapsStartToLeftAndEndToRight() {
    AlertDialog dialog =
        newBuilder(PORTRAIT_MDPI)
            .setBackgroundInsetStart(50)
            .setBackgroundInsetTop(20)
            .setBackgroundInsetEnd(30)
            .setBackgroundInsetBottom(40)
            .show();
    assertPadding(dialog, 50, 20, 30, 40);
  }

  @Test
  public void explicitInsets_rtl_mapsStartToRightAndEndToLeft() {
    AlertDialog dialog =
        newBuilder(PORTRAIT_RTL_MDPI)
            .setBackgroundInsetStart(50)
            .setBackgroundInsetTop(20)
            .setBackgroundInsetEnd(30)
            .setBackgroundInsetBottom(40)
            .show();
    assertPadding(dialog, 30, 20, 50, 40);
  }

  private static MaterialAlertDialogBuilder newBuilder(String qualifiers) {
    RuntimeEnvironment.setQualifiers(qualifiers);
    AppCompatActivity activity = Robolectric.buildActivity(TestActivity.class).setup().get();
    return new MaterialAlertDialogBuilder(activity).setMessage("Message");
  }

  private static AlertDialog showDialog(String qualifiers) {
    AlertDialog dialog = newBuilder(qualifiers).show();
    ShadowLooper.idleMainLooper();
    return dialog;
  }

  private static void assertPadding(AlertDialog dialog, int left, int top, int right, int bottom) {
    Rect padding = new Rect();
    dialog.getWindow().getDecorView().getBackground().getPadding(padding);
    assertThat(padding).isEqualTo(new Rect(left, top, right, bottom));
  }

  private static class TestActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);
      setTheme(R.style.Theme_Material3_Light_NoActionBar);
    }
  }
}
