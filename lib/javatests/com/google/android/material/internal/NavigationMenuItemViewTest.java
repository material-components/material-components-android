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
package com.google.android.material.internal;

import com.google.android.material.test.R;

import static android.os.Build.VERSION_CODES.O;
import static com.google.common.truth.Truth.assertThat;

import android.content.Context;
import androidx.appcompat.view.menu.MenuBuilder;
import androidx.appcompat.view.menu.MenuItemImpl;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.test.core.app.ApplicationProvider;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Tests for {@link NavigationMenuItemView}. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = O)
public final class NavigationMenuItemViewTest {

  private static final int MENU_TYPE = 0;

  private final Context context = ApplicationProvider.getApplicationContext();

  @Before
  public void themeApplicationContext() {
    context.setTheme(R.style.Theme_MaterialComponents_Light);
  }

  @Test
  public void checkableItem_hasTabRoleDescription() {
    AccessibilityNodeInfoCompat info = createTextViewNodeInfo(/* checkable= */ true);

    assertThat(info.isCheckable()).isTrue();
    assertThat(info.getRoleDescription().toString())
        .isEqualTo(context.getString(R.string.item_view_role_description));
  }

  @Test
  public void nonCheckableItem_isAnnouncedAsButton() {
    AccessibilityNodeInfoCompat info = createTextViewNodeInfo(/* checkable= */ false);

    assertThat(info.isCheckable()).isFalse();
    assertThat(info.getRoleDescription()).isNull();
    assertThat(info.getClassName().toString()).isEqualTo(Button.class.getName());
  }

  @Test
  public void recycledItemView_updatesRoleWhenCheckableChanges() {
    NavigationMenuItemView itemView = new NavigationMenuItemView(context);

    AccessibilityNodeInfoCompat checkableInfo =
        initializeAndGetTextViewNodeInfo(itemView, /* checkable= */ true);
    assertThat(checkableInfo.getRoleDescription().toString())
        .isEqualTo(context.getString(R.string.item_view_role_description));

    AccessibilityNodeInfoCompat nonCheckableInfo =
        initializeAndGetTextViewNodeInfo(itemView, /* checkable= */ false);
    assertThat(nonCheckableInfo.getRoleDescription()).isNull();
    assertThat(nonCheckableInfo.getClassName().toString()).isEqualTo(Button.class.getName());

    AccessibilityNodeInfoCompat checkableAgainInfo =
        initializeAndGetTextViewNodeInfo(itemView, /* checkable= */ true);
    assertThat(checkableAgainInfo.isCheckable()).isTrue();
    assertThat(checkableAgainInfo.getRoleDescription().toString())
        .isEqualTo(context.getString(R.string.item_view_role_description));
  }

  private AccessibilityNodeInfoCompat createTextViewNodeInfo(boolean checkable) {
    return initializeAndGetTextViewNodeInfo(new NavigationMenuItemView(context), checkable);
  }

  private AccessibilityNodeInfoCompat initializeAndGetTextViewNodeInfo(
      NavigationMenuItemView itemView, boolean checkable) {
    MenuBuilder menuBuilder = new MenuBuilder(context);
    MenuItemImpl menuItem = (MenuItemImpl) menuBuilder.add("menu item title");
    menuItem.setCheckable(checkable);
    itemView.initialize(menuItem, MENU_TYPE);

    View textView = itemView.findViewById(R.id.design_menu_item_text);
    AccessibilityNodeInfo info = AccessibilityNodeInfo.obtain();
    textView.onInitializeAccessibilityNodeInfo(info);
    return AccessibilityNodeInfoCompat.wrap(info);
  }
}
