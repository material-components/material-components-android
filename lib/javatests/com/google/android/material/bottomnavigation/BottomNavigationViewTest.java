/*
 * Copyright 2018 The Android Open Source Project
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
package com.google.android.material.bottomnavigation;

import com.google.android.material.test.R;

import static com.google.common.truth.Truth.assertThat;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.os.Looper;
import android.view.ContextThemeWrapper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.MeasureSpec;
import android.view.ViewGroup.LayoutParams;
import androidx.test.core.app.ApplicationProvider;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.internal.DoNotInstrument;

/** Tests for {@link BottomNavigationView}. */
@RunWith(RobolectricTestRunner.class)
@DoNotInstrument
public final class BottomNavigationViewTest {

  private static final int WIDTH = 600;
  private static final int FIRST_ITEM_ID = 1;
  private static final int SECOND_ITEM_ID = 2;
  private static final int THIRD_ITEM_ID = 3;

  private final Context context = ApplicationProvider.getApplicationContext();

  @Before
  public void themeApplicationContext() {
    context.setTheme(R.style.Theme_MaterialComponents_Light);
  }

  @Test
  public void testSetSelectedItemId_itemIsSelected() {
    BottomNavigationView bottomNavigation = new BottomNavigationView(context);
    Menu menu = bottomNavigation.getMenu();
    menu.add(Menu.NONE, 123, Menu.NONE, "first item");
    MenuItem selectedItem = menu.add(Menu.NONE, 456, Menu.NONE, "second item");
    menu.add(Menu.NONE, 789, Menu.NONE, "third item");

    bottomNavigation.setSelectedItemId(selectedItem.getItemId());

    assertThat(bottomNavigation.getSelectedItemId()).isEqualTo(selectedItem.getItemId());
  }

  @Test
  public void testAddItem_atSelectedIndex_selectedItemDoesNotChange() {
    int selectedItemOrder = Menu.CATEGORY_CONTAINER + 2;

    // Create a BottomNavigationView with a selected item.
    BottomNavigationView bottomNavigation = new BottomNavigationView(context);
    Menu menu = bottomNavigation.getMenu();
    MenuItem selectedItem = menu.add(Menu.NONE, 123, selectedItemOrder, "selected item");
    bottomNavigation.setSelectedItemId(selectedItem.getItemId());

    // Add another item, with a lower order than the selected item, so that its index is the
    // selected item's old index.
    menu.add(Menu.NONE, 456, selectedItemOrder - 1, "other item");

    // Assert that the selected item is still selected.
    assertThat(bottomNavigation.getSelectedItemId()).isEqualTo(selectedItem.getItemId());
  }

  @Test
  public void testRemoveBadgeEmptyMenu() {
    BottomNavigationView bottomNavigation = new BottomNavigationView(context);
    Menu menu = bottomNavigation.getMenu();
    assertThat(menu.size()).isEqualTo(0);
    bottomNavigation.removeBadge(123);
    // No exception expected.
  }

  @Test
  public void testHideItemAndSelectAnotherInSameFrame_doesNotAnimate() {
    BottomNavigationView bottomNavigation = createAttachedBottomNavigationWithThreeItems();
    int initialLeft = bottomNavigation.findViewById(SECOND_ITEM_ID).getLeft();

    // Hiding an item rebuilds the item views. Selecting another item before the next layout pass
    // shouldn't animate the rebuilt views from their stale positions.
    Menu menu = bottomNavigation.getMenu();
    menu.findItem(THIRD_ITEM_ID).setVisible(false);
    menu.findItem(SECOND_ITEM_ID).setChecked(true);
    layout(bottomNavigation);
    View secondItem = bottomNavigation.findViewById(SECOND_ITEM_ID);
    int finalLeft = secondItem.getLeft();
    bottomNavigation.getViewTreeObserver().dispatchOnPreDraw();

    assertThat(finalLeft).isNotEqualTo(initialLeft);
    assertThat(secondItem.getLeft()).isEqualTo(finalLeft);
    assertThat(getActiveIndicator(secondItem).getAlpha()).isEqualTo(1F);
  }

  @Test
  public void testSelectItem_laidOut_animatesActiveIndicator() {
    BottomNavigationView bottomNavigation = createAttachedBottomNavigationWithThreeItems();

    bottomNavigation.getMenu().findItem(SECOND_ITEM_ID).setChecked(true);
    View secondItem = bottomNavigation.findViewById(SECOND_ITEM_ID);

    // The animation has started but the clock hasn't advanced, so the indicator is still hidden.
    assertThat(getActiveIndicator(secondItem).getAlpha()).isLessThan(1F);
    bottomNavigation.getViewTreeObserver().dispatchOnPreDraw();
  }

  private BottomNavigationView createAttachedBottomNavigationWithThreeItems() {
    Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
    BottomNavigationView bottomNavigation =
        new BottomNavigationView(new ContextThemeWrapper(activity, R.style.Theme_Material3_Light));
    Menu menu = bottomNavigation.getMenu();
    menu.add(Menu.NONE, FIRST_ITEM_ID, Menu.NONE, "first item");
    menu.add(Menu.NONE, SECOND_ITEM_ID, Menu.NONE, "second item");
    menu.add(Menu.NONE, THIRD_ITEM_ID, Menu.NONE, "third item");
    activity.setContentView(
        bottomNavigation, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
    layout(bottomNavigation);
    shadowOf(Looper.getMainLooper()).idle();
    return bottomNavigation;
  }

  private static void layout(View view) {
    view.measure(
        MeasureSpec.makeMeasureSpec(WIDTH, MeasureSpec.EXACTLY),
        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
    view.layout(0, 0, WIDTH, view.getMeasuredHeight());
  }

  private static View getActiveIndicator(View itemView) {
    return itemView.findViewById(R.id.navigation_bar_item_active_indicator_view);
  }
}
