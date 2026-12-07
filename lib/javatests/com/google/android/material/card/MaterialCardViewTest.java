/*
 * Copyright 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.android.material.card;

import com.google.android.material.test.R;

import static com.google.common.truth.Truth.assertThat;

import android.app.Activity;
import android.content.Context;
import android.os.Build.VERSION_CODES;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.widget.FrameLayout;
import androidx.test.core.app.ApplicationProvider;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

/** Tests for {@link MaterialCardView}. */
@RunWith(RobolectricTestRunner.class)
public class MaterialCardViewTest {

  private final Context context = ApplicationProvider.getApplicationContext();

  @Before
  public void themeApplicationContext() {
    context.setTheme(R.style.Theme_MaterialComponents_Light_NoActionBar_Bridge);
  }

  @Test
  @Config(sdk = {Config.OLDEST_SDK, VERSION_CODES.R})
  public void setChecked_sendsCheckedContentChangeEvents() {
    MaterialCardView card = new MaterialCardView(context);
    card.setClickable(true);
    card.setCheckable(true);
    List<AccessibilityEvent> events = captureAccessibilityEvents(card);

    card.setChecked(true);
    card.setChecked(true);
    card.toggle();

    assertThat(events).hasSize(2);
    assertThat(events.get(0).getEventType())
        .isEqualTo(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
    assertThat(events.get(0).getContentChangeTypes())
        .isEqualTo(AccessibilityEvent.CONTENT_CHANGE_TYPE_CHECKED);
    assertThat(events.get(0).isChecked()).isTrue();
    assertThat(events.get(1).getEventType())
        .isEqualTo(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
    assertThat(events.get(1).getContentChangeTypes())
        .isEqualTo(AccessibilityEvent.CONTENT_CHANGE_TYPE_CHECKED);
    assertThat(events.get(1).isChecked()).isFalse();
  }

  @Test
  public void setChecked_whenNotImportantForAccessibility_doesNotSendEvent() {
    MaterialCardView card = new MaterialCardView(context);
    card.setClickable(true);
    card.setCheckable(true);
    card.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    List<AccessibilityEvent> events = captureAccessibilityEvents(card);

    card.setChecked(true);

    assertThat(events).isEmpty();
  }

  @Test
  public void setChecked_whenListenerRevertsCheckedState_sendsOnlyFinalStateEvent() {
    MaterialCardView card = new MaterialCardView(context);
    card.setClickable(true);
    card.setCheckable(true);
    card.setOnCheckedChangeListener((c, isChecked) -> c.setChecked(false));
    List<AccessibilityEvent> events = captureAccessibilityEvents(card);

    card.setChecked(true);

    assertThat(card.isChecked()).isFalse();
    assertThat(events).hasSize(1);
    assertThat(events.get(0).getEventType())
        .isEqualTo(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
    assertThat(events.get(0).getContentChangeTypes())
        .isEqualTo(AccessibilityEvent.CONTENT_CHANGE_TYPE_CHECKED);
    assertThat(events.get(0).isChecked()).isFalse();
  }

  private static List<AccessibilityEvent> captureAccessibilityEvents(MaterialCardView card) {
    Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
    FrameLayout host = new FrameLayout(activity);
    host.addView(card);
    activity.setContentView(host);

    AccessibilityManager accessibilityManager =
        (AccessibilityManager) card.getContext().getSystemService(Context.ACCESSIBILITY_SERVICE);
    Shadows.shadowOf(accessibilityManager).setEnabled(true);

    List<AccessibilityEvent> events = new ArrayList<>();
    host.setAccessibilityDelegate(
        new View.AccessibilityDelegate() {
          @Override
          public boolean onRequestSendAccessibilityEvent(
              ViewGroup hostView, View child, AccessibilityEvent event) {
            events.add(event);
            return false;
          }
        });
    return events;
  }
}
