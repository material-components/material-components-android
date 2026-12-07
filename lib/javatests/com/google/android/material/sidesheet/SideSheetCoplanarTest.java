/*
 * Copyright (C) 2022 The Android Open Source Project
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

package com.google.android.material.sidesheet;

import com.google.android.material.test.R;

import static com.google.common.truth.Truth.assertThat;
import static org.robolectric.Shadows.shadowOf;

import android.content.pm.ApplicationInfo;
import android.os.Build.VERSION_CODES;
import android.os.Bundle;
import android.os.Looper;
import android.os.Parcelable;
import androidx.appcompat.app.AppCompatActivity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup.MarginLayoutParams;
import android.widget.FrameLayout;
import androidx.activity.BackEventCompat;
import androidx.annotation.NonNull;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams;
import androidx.customview.widget.ViewDragHelper;
import java.util.concurrent.TimeUnit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowChoreographer;

/** Tests for {@link SideSheetBehavior}. */
@RunWith(RobolectricTestRunner.class)
public class SideSheetCoplanarTest {

  private CoordinatorLayout coordinatorLayout;
  private View sideSheet;
  private SideSheetBehavior<View> sideSheetBehavior;

  private static final int COPLANAR_SIBLING_ID_1 = R.id.coplanar_sibling_1;
  private static final int COPLANAR_SIBLING_ID_2 = R.id.coplanar_sibling_2;
  private View coplanarSibling1;
  private View coplanarSibling2;

  @Before
  public void setUp() throws Exception {
    AppCompatActivity activity = Robolectric.buildActivity(TestActivity.class).setup().get();
    coordinatorLayout =
        (CoordinatorLayout)
            activity.getLayoutInflater().inflate(R.layout.test_coplanar_side_sheet, null);
    sideSheet = coordinatorLayout.findViewById(R.id.test_coplanar_side_sheet_container);
    sideSheetBehavior = SideSheetBehavior.from(sideSheet);

    coplanarSibling1 = coordinatorLayout.findViewById(COPLANAR_SIBLING_ID_1);
    coplanarSibling2 = coordinatorLayout.findViewById(COPLANAR_SIBLING_ID_2);

    activity.setContentView(coordinatorLayout);

    // Wait until the layout is measured.
    shadowOf(Looper.getMainLooper()).idle();
  }

  @Test
  public void test_onSetUp_coplanarSiblingIsNull() {
    assertThat(sideSheetBehavior.getCoplanarSiblingView()).isNull();
  }

  @Test
  public void test_setCoplanarSiblingByViewWithPreexistingViewById_viewIsSet() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.setCoplanarSiblingView(coplanarSibling2);
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(sideSheetBehavior.getCoplanarSiblingView()).isEqualTo(coplanarSibling2);
  }

  @Test
  public void test_setCoplanarSiblingByViewWithPreexistingView_viewIsSet() {
    sideSheetBehavior.setCoplanarSiblingView(coplanarSibling2);
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(sideSheetBehavior.getCoplanarSiblingView()).isEqualTo(coplanarSibling1);
  }

  @Test
  public void test_setCoplanarSiblingById_viewIsSet() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_2);
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(sideSheetBehavior.getCoplanarSiblingView()).isEqualTo(coplanarSibling2);
  }

  @Test
  public void test_setCoplanarSiblingByView_viewIsSet() {
    sideSheetBehavior.setCoplanarSiblingView(coplanarSibling1);
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(sideSheetBehavior.getCoplanarSiblingView()).isEqualTo(coplanarSibling1);
  }

  @Test
  public void test_setCoplanarSiblingViewNull_siblingIsNull() {
    sideSheetBehavior.setCoplanarSiblingView(coplanarSibling1);
    sideSheetBehavior.setCoplanarSiblingView(null);
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(sideSheetBehavior.getCoplanarSiblingView()).isEqualTo(null);
  }

  @Test
  public void test_setCoplanarSiblingViewNullById_siblingIsNull() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.setCoplanarSiblingViewId(View.NO_ID);
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(sideSheetBehavior.getCoplanarSiblingView()).isEqualTo(null);
  }

  @Test
  public void test_expand_coplanarSiblingMarginIsUpdated() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();

    MarginLayoutParams layoutParams = (MarginLayoutParams) coplanarSibling1.getLayoutParams();
    assertThat(layoutParams.rightMargin).isEqualTo(sideSheet.getWidth());
  }

  @Test
  public void test_coplanarSiblingMarginMaintainedAcrossLayoutPass() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();

    // Trigger re-layout (e.g., config change/dark mode).
    coordinatorLayout.requestLayout();
    shadowOf(Looper.getMainLooper()).idle();

    MarginLayoutParams layoutParams = (MarginLayoutParams) coplanarSibling1.getLayoutParams();
    assertThat(layoutParams.rightMargin).isEqualTo(sideSheet.getWidth());
  }

  @Test
  public void test_coplanarSiblingMarginMaintainedAcrossStateRestoration() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();

    Parcelable savedState = sideSheetBehavior.onSaveInstanceState(coordinatorLayout, sideSheet);

    SideSheetBehavior<View> newBehavior = new SideSheetBehavior<>();
    newBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    newBehavior.onRestoreInstanceState(coordinatorLayout, sideSheet, savedState);

    LayoutParams params = (LayoutParams) sideSheet.getLayoutParams();
    params.setBehavior(newBehavior);
    sideSheet.setLayoutParams(params);

    coordinatorLayout.requestLayout();
    shadowOf(Looper.getMainLooper()).idle();

    MarginLayoutParams layoutParams = (MarginLayoutParams) coplanarSibling1.getLayoutParams();
    assertThat(layoutParams.rightMargin).isEqualTo(sideSheet.getWidth());
  }

  @Test
  public void test_hide_coplanarSiblingMarginIsResetToZero() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();

    MarginLayoutParams layoutParams = (MarginLayoutParams) coplanarSibling1.getLayoutParams();
    assertThat(layoutParams.rightMargin).isEqualTo(sideSheet.getWidth());

    sideSheetBehavior.hide();
    shadowOf(Looper.getMainLooper()).idle();

    coordinatorLayout.requestLayout();
    shadowOf(Looper.getMainLooper()).idle();

    layoutParams = (MarginLayoutParams) coplanarSibling1.getLayoutParams();
    assertThat(layoutParams.rightMargin).isEqualTo(0);
  }

  @Test
  public void test_hideSecondSheet_keepsOpenSheetMargin() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();
    SideSheetBehavior<View> secondSheetBehavior = addSecondSideSheet(Gravity.RIGHT);
    secondSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();

    secondSheetBehavior.hide();
    shadowOf(Looper.getMainLooper()).idle();
    coordinatorLayout.requestLayout();
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(sideSheet.getWidth());
  }

  @Test
  public void test_hideWiderSheet_fallsBackToNarrowerOpenSheetMargin() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();
    SideSheetBehavior<View> secondSheetBehavior = addSecondSideSheet(Gravity.RIGHT);
    secondSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();
    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(sideSheet.getWidth());

    sideSheetBehavior.hide();
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(sideSheet.getWidth() / 2);
  }

  @Test
  public void test_leftAndRightSheets_updateIndependentMargins() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();
    SideSheetBehavior<View> leftSheetBehavior = addSecondSideSheet(Gravity.LEFT);
    leftSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(sideSheet.getWidth());
    assertThat(getSiblingLayoutParams().leftMargin).isEqualTo(sideSheet.getWidth() / 2);

    leftSheetBehavior.hide();
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(getSiblingLayoutParams().leftMargin).isEqualTo(0);
    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(sideSheet.getWidth());
  }

  @Test
  public void test_leftGravityWithMargin_hide_coplanarSiblingMarginIsResetToZero() {
    LayoutParams sheetParams = (LayoutParams) sideSheet.getLayoutParams();
    sheetParams.gravity = Gravity.LEFT;
    sheetParams.leftMargin = 16;
    sideSheet.setLayoutParams(sheetParams);
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();
    assertThat(getSiblingLayoutParams().leftMargin).isEqualTo(sideSheet.getRight());

    sideSheetBehavior.hide();
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(getSiblingLayoutParams().leftMargin).isEqualTo(0);
  }

  @Test
  public void test_switchGravityToLeft_coplanarSiblingMarginMovesToLeft() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();

    LayoutParams sheetParams = (LayoutParams) sideSheet.getLayoutParams();
    sheetParams.gravity = Gravity.LEFT;
    sideSheet.setLayoutParams(sheetParams);
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(getSiblingLayoutParams().leftMargin).isEqualTo(sideSheet.getWidth());
    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(0);
  }

  @Test
  public void test_switchAndClearCoplanarSibling_resetsPreviousSiblingMargin() {
    sideSheetBehavior.setCoplanarSiblingView(coplanarSibling1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();
    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(sideSheet.getWidth());

    sideSheetBehavior.setCoplanarSiblingView(coplanarSibling2);
    shadowOf(Looper.getMainLooper()).idle();
    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(0);
    assertThat(((MarginLayoutParams) coplanarSibling2.getLayoutParams()).rightMargin)
        .isEqualTo(sideSheet.getWidth());

    sideSheetBehavior.setCoplanarSiblingView(null);
    shadowOf(Looper.getMainLooper()).idle();
    assertThat(((MarginLayoutParams) coplanarSibling2.getLayoutParams()).rightMargin).isEqualTo(0);
  }

  @Test
  public void test_cancelBackProgress_restoresCoplanarSiblingMargin() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();

    sideSheetBehavior.startBackProgress(
        new BackEventCompat(/* touchX= */ 0f, /* touchY= */ 0f, 0f, BackEventCompat.EDGE_LEFT));
    sideSheetBehavior.updateBackProgress(
        new BackEventCompat(/* touchX= */ 0f, /* touchY= */ 0f, 0.5f, BackEventCompat.EDGE_LEFT));
    shadowOf(Looper.getMainLooper()).idle();
    assertThat(getSiblingLayoutParams().rightMargin).isGreaterThan(0);
    assertThat(getSiblingLayoutParams().rightMargin).isLessThan(sideSheet.getWidth());

    sideSheetBehavior.cancelBackProgress();
    shadowOf(Looper.getMainLooper()).idle();
    assertThat(sideSheet.getScaleX()).isEqualTo(1f);
    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(sideSheet.getWidth());
  }

  @Test
  @Config(sdk = VERSION_CODES.UPSIDE_DOWN_CAKE)
  public void test_handleBackInvoked_api34_updatesCoplanarSiblingMarginDuringAndAfterFinish() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();
    sideSheetBehavior.startBackProgress(
        new BackEventCompat(/* touchX= */ 0f, /* touchY= */ 0f, 0f, BackEventCompat.EDGE_LEFT));
    sideSheetBehavior.updateBackProgress(
        new BackEventCompat(/* touchX= */ 0f, /* touchY= */ 0f, 0.5f, BackEventCompat.EDGE_LEFT));

    ShadowChoreographer.setPaused(true);
    try {
      sideSheetBehavior.handleBackInvoked();
      shadowOf(Looper.getMainLooper()).idleFor(100, TimeUnit.MILLISECONDS);
      assertThat(sideSheet.getTranslationX()).isGreaterThan(0f);
      assertThat(getSiblingLayoutParams().rightMargin).isGreaterThan(0);
      assertThat(getSiblingLayoutParams().rightMargin).isLessThan(sideSheet.getWidth());
    } finally {
      ShadowChoreographer.setPaused(false);
    }
    shadowOf(Looper.getMainLooper()).idleFor(200, TimeUnit.MILLISECONDS);

    assertThat(sideSheetBehavior.getState()).isEqualTo(SideSheetBehavior.STATE_HIDDEN);
    assertThat(sideSheet.getTranslationX()).isEqualTo(0f);
    assertThat(sideSheet.getScaleX()).isEqualTo(1f);
    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(0);
  }

  @Test
  public void test_finishBackProgress_appliesTranslationXBeforeUpdateListener() {
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();

    int[] frames = {0};
    boolean[] mismatched = {false};
    sideSheetBehavior
        .getBackHelper()
        .finishBackProgress(
            new BackEventCompat(
                /* touchX= */ 0f, /* touchY= */ 0f, 0.5f, BackEventCompat.EDGE_LEFT),
            Gravity.RIGHT,
            /* animatorListener= */ null,
            animation -> {
              frames[0]++;
              if (Float.compare(sideSheet.getTranslationX(), (Float) animation.getAnimatedValue())
                  != 0) {
                mismatched[0] = true;
              }
            });
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(frames[0]).isGreaterThan(1);
    assertThat(mismatched[0]).isFalse();
  }

  @Test
  @Config(sdk = VERSION_CODES.TIRAMISU)
  public void test_handleBackInvoked_preApi34_resetsBackProgressAndHides() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();
    sideSheetBehavior.startBackProgress(
        new BackEventCompat(/* touchX= */ 0f, /* touchY= */ 0f, 0f, BackEventCompat.EDGE_LEFT));
    sideSheetBehavior.updateBackProgress(
        new BackEventCompat(/* touchX= */ 0f, /* touchY= */ 0f, 0.5f, BackEventCompat.EDGE_LEFT));
    assertThat(sideSheet.getScaleX()).isLessThan(1f);

    sideSheetBehavior.handleBackInvoked();
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(sideSheet.getScaleX()).isEqualTo(1f);
    assertThat(sideSheetBehavior.getState()).isEqualTo(SideSheetBehavior.STATE_HIDDEN);
    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(0);
  }

  @Test
  public void test_switchGravityWhileSettling_abortsDragAndMovesMargin() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    shadowOf(Looper.getMainLooper()).idle();

    sideSheetBehavior.expand();
    assertThat(sideSheetBehavior.getState()).isEqualTo(SideSheetBehavior.STATE_SETTLING);

    LayoutParams sheetParams = (LayoutParams) sideSheet.getLayoutParams();
    sheetParams.gravity = Gravity.LEFT;
    ShadowChoreographer.setPaused(true);
    try {
      sideSheet.setLayoutParams(sheetParams);
      shadowOf(Looper.getMainLooper()).idleFor(20, TimeUnit.MILLISECONDS);
      assertThat(sideSheetBehavior.getState()).isEqualTo(SideSheetBehavior.STATE_EXPANDED);
      assertThat(sideSheetBehavior.getViewDragHelper().getViewDragState())
          .isEqualTo(ViewDragHelper.STATE_IDLE);
      assertThat(getSiblingLayoutParams().leftMargin).isEqualTo(sideSheet.getWidth());
      assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(0);
    } finally {
      ShadowChoreographer.setPaused(false);
    }
    shadowOf(Looper.getMainLooper()).idleFor(300, TimeUnit.MILLISECONDS);
    assertThat(getSiblingLayoutParams().leftMargin).isEqualTo(sideSheet.getWidth());
    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(0);
  }

  @Test
  public void test_switchGravityWhileDragging_restoresStableStateAndMovesMargin() {
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();
    sideSheetBehavior.setStateInternal(SideSheetBehavior.STATE_DRAGGING);

    LayoutParams sheetParams = (LayoutParams) sideSheet.getLayoutParams();
    sheetParams.gravity = Gravity.LEFT;
    sideSheet.setLayoutParams(sheetParams);
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(sideSheetBehavior.getState()).isEqualTo(SideSheetBehavior.STATE_EXPANDED);
    assertThat(getSiblingLayoutParams().leftMargin).isEqualTo(sideSheet.getWidth());
    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(0);
  }

  @Test
  public void test_switchLayoutDirectionToRtl_coplanarSiblingMarginMovesToLeft() {
    coordinatorLayout.getContext().getApplicationInfo().flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
    sideSheetBehavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();
    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(sideSheet.getWidth());
    assertThat(getSiblingLayoutParams().leftMargin).isEqualTo(0);

    coordinatorLayout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(coordinatorLayout.getLayoutDirection()).isEqualTo(View.LAYOUT_DIRECTION_RTL);
    assertThat(getSiblingLayoutParams().leftMargin).isEqualTo(sideSheet.getWidth());
    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(0);
  }

  @Test
  public void test_siblingLaidOutAfterSheet_isRemeasuredWithUpdatedMargin() {
    LayoutParams siblingParams = (LayoutParams) coplanarSibling1.getLayoutParams();
    siblingParams.setBehavior(
        new CoordinatorLayout.Behavior<View>() {
          @Override
          public boolean layoutDependsOn(
              @NonNull CoordinatorLayout parent, @NonNull View child, @NonNull View dependency) {
            return dependency == sideSheet;
          }
        });
    shadowOf(Looper.getMainLooper()).idle();
    sideSheetBehavior.expand();
    shadowOf(Looper.getMainLooper()).idle();
    assertThat(coplanarSibling1.getWidth()).isEqualTo(coordinatorLayout.getWidth());

    sideSheetBehavior.setCoplanarSiblingView(coplanarSibling1);
    shadowOf(Looper.getMainLooper()).idle();

    assertThat(getSiblingLayoutParams().rightMargin).isEqualTo(sideSheet.getWidth());
    assertThat(coplanarSibling1.getWidth())
        .isEqualTo(coordinatorLayout.getWidth() - sideSheet.getWidth());
  }

  private MarginLayoutParams getSiblingLayoutParams() {
    return (MarginLayoutParams) coplanarSibling1.getLayoutParams();
  }

  private SideSheetBehavior<View> addSecondSideSheet(int gravity) {
    SideSheetBehavior<View> behavior = new SideSheetBehavior<>();
    behavior.setCoplanarSiblingViewId(COPLANAR_SIBLING_ID_1);
    LayoutParams params = new LayoutParams(sideSheet.getWidth() / 2, LayoutParams.MATCH_PARENT);
    params.gravity = gravity;
    params.setBehavior(behavior);
    coordinatorLayout.addView(new FrameLayout(coordinatorLayout.getContext()), params);
    shadowOf(Looper.getMainLooper()).idle();
    return behavior;
  }

  private static class TestActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle bundle) {
      super.onCreate(bundle);
      setTheme(R.style.Theme_Material3_Light_NoActionBar);
    }
  }
}
