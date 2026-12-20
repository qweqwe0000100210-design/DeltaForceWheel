package com.dsh.deltawheel;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
public final class MainActivity extends Activity {
    private static final int DEVELOPER_TAP_TARGET = 10;
    private static final long DEVELOPER_TAP_TIMEOUT_MS = 2000;
    private static final int MODE_OPERATORS = 1;
    private static final int MODE_WEAPONS = 0;
    private String configSignature;
    private float density;
    private int developerTapCount;
    private long developerTapLastAt;
    private final List<Weapon> allWeapons = WeaponData.createAll();
    private final List<Operator> allOperators = OperatorData.createAll();
    private final List<WheelSection> sections = new ArrayList(2);
    private Set<String> enabledWeaponNames = new HashSet();
    private Set<String> enabledOperatorNames = new HashSet();
    private Map<String, Float> weaponWeights = new HashMap();
    private Map<String, Float> operatorWeights = new HashMap();

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.density = getResources().getDisplayMetrics().density;
        loadConfig();
        Window window = getWindow();
        window.addFlags(Integer.MIN_VALUE);
        window.setStatusBarColor(Palette.BG);
        window.setNavigationBarColor(Palette.BG);
        window.getDecorView().setSystemUiVisibility(0);
        setContentView(buildContent());
    }

    @Override
    protected void onResume() {
        super.onResume();
        String strCurrentSignature = WheelConfig.currentSignature(this);
        String str = this.configSignature;
        if (str == null || !str.equals(strCurrentSignature)) {
            for (WheelSection wheelSection : this.sections) {
                if (wheelSection.wheel != null) {
                    wheelSection.wheel.cancelSpin();
                }
            }
            loadConfig();
            setContentView(buildContent());
        }
    }

    private void loadConfig() {
        this.enabledWeaponNames = WheelConfig.getEnabledWeaponNames(this);
        this.enabledOperatorNames = WheelConfig.getEnabledOperatorNames(this);
        this.weaponWeights = WheelConfig.getWeaponWeights(this);
        Map<String, Float> operatorWeights = WheelConfig.getOperatorWeights(this);
        this.operatorWeights = operatorWeights;
        this.configSignature = WheelConfig.signature(this.enabledWeaponNames, this.enabledOperatorNames, this.weaponWeights, operatorWeights);
    }

    private View buildContent() {
        this.sections.clear();
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(2);
        scrollView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override
            public final void onScrollChange(View view, int i, int i2, int i3, int i4) {
                MainActivity.this.onScrollResetDeveloperTaps(view, i, i2, i3, i4);
            }
        });
        scrollView.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{-15919341, Palette.BG}));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(16.0f), dp(14.0f), dp(16.0f), dp(28.0f));
        linearLayout.setClickable(true);
        linearLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                MainActivity.this.onBlankAreaClick(view);
            }
        });
        scrollView.addView(linearLayout, new FrameLayout.LayoutParams(-1, -2));
        View view = new View(this);
        view.setBackground(rounded(Palette.ACCENT, 2.0f));
        linearLayout.addView(view, new LinearLayout.LayoutParams(dp(28.0f), dp(3.0f)));
        TextView textViewText = text("DELTA FORCE  /  S12 微光", 10.5f, Palette.ACCENT, 1);
        textViewText.setLetterSpacing(0.1f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.topMargin = dp(11.0f);
        linearLayout.addView(textViewText, layoutParams);
        TextView textViewText2 = text("三角洲转盘", 30.0f, Palette.TEXT, 1);
        textViewText2.setLetterSpacing(-0.015f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.topMargin = dp(4.0f);
        linearLayout.addView(textViewText2, layoutParams2);
        TextView textViewText3 = text("两个独立转盘 · 先抽类型再抽结果", 12.5f, Palette.TEXT_DIM, 0);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams3.topMargin = dp(7.0f);
        linearLayout.addView(textViewText3, layoutParams3);
        WheelSection wheelSection = new WheelSection(0);
        this.sections.add(wheelSection);
        View viewCreateView = wheelSection.createView();
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams4.topMargin = dp(16.0f);
        linearLayout.addView(viewCreateView, layoutParams4);
        WheelSection wheelSection2 = new WheelSection(1);
        this.sections.add(wheelSection2);
        View viewCreateView2 = wheelSection2.createView();
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams5.topMargin = dp(16.0f);
        linearLayout.addView(viewCreateView2, layoutParams5);
        TextView textViewText4 = text("国服 S12「微光」 · 数据截至 2026.12", 10.5f, Palette.TEXT_FAINT, 0);
        textViewText4.setGravity(1);
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams6.topMargin = dp(18.0f);
        linearLayout.addView(textViewText4, layoutParams6);
        addInfoLinks(linearLayout);
        return scrollView;
    }
    void onScrollResetDeveloperTaps(View view, int i, int i2, int i3, int i4) {
        resetDeveloperTapCounter();
    }
    void onBlankAreaClick(View view) {
        registerBlankAreaTap();
    }

    private void addInfoLinks(LinearLayout linearLayout) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.addView(infoButton("使用教程", new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                MainActivity.this.onTutorialClick(view);
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewInfoButton = infoButton("更新日志", new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                MainActivity.this.onChangelogClick(view);
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = dp(10.0f);
        linearLayout2.addView(textViewInfoButton, layoutParams);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(14.0f);
        linearLayout.addView(linearLayout2, layoutParams2);
    }
    void onTutorialClick(View view) {
        InfoActivity.open(this, "tutorial");
    }
    void onChangelogClick(View view) {
        InfoActivity.open(this, "changelog");
    }

    private TextView infoButton(String str, View.OnClickListener onClickListener) {
        TextView textViewText = text(str, 13.0f, Palette.ACCENT, 1);
        textViewText.setGravity(17);
        textViewText.setPadding(dp(12.0f), dp(12.0f), dp(12.0f), dp(12.0f));
        textViewText.setMinHeight(dp(48.0f));
        textViewText.setClickable(true);
        textViewText.setFocusable(true);
        GradientDrawable gradientDrawableRounded = rounded(Palette.SURFACE_HIGH, 14.0f);
        gradientDrawableRounded.setStroke(Math.max(1, dp(1.0f)), withAlpha(Palette.ACCENT, 120));
        textViewText.setBackground(gradientDrawableRounded);
        textViewText.setOnClickListener(onClickListener);
        return textViewText;
    }

    private final class WheelSection implements WheelView.OnSpinnerListener {
        private static final int STAGE_ITEM = 1;
        private static final int STAGE_RESULT = 2;
        private static final int STAGE_TYPE = 0;
        private TextView button;
        private TextView cancelButton;
        private LinearLayout historyRow;
        private HorizontalScrollView historyScroller;
        private TextView historyTitle;
        private TextView info;
        private TextView resetTypeLink;
        private LinearLayout resultCard;
        private View resultDot;
        private TextView resultLabel;
        private TextView resultMeta;
        private TextView resultName;
        private TextView returnInitialLink;
        private final int sectionMode;
        private WheelView wheel;
        private final List<CategoryItem> typeItems = new ArrayList();
        private final List<WheelItem> activeItems = new ArrayList();
        private final List<WheelItem> history = new ArrayList();
        private int stage = 0;
        private int selectedFilter = -1;
        private String selectedTypeName = "";

        WheelSection(int i) {
            this.sectionMode = i;
            buildTypeItems();
        }

        View createView() {
            LinearLayout linearLayout = new LinearLayout(MainActivity.this);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(MainActivity.this.dp(14.0f), MainActivity.this.dp(14.0f), MainActivity.this.dp(14.0f), MainActivity.this.dp(16.0f));
            GradientDrawable gradientDrawableRounded = MainActivity.this.rounded(Palette.SURFACE, 20.0f);
            gradientDrawableRounded.setStroke(Math.max(1, MainActivity.this.dp(1.0f)), Palette.OUTLINE);
            linearLayout.setBackground(gradientDrawableRounded);
            LinearLayout linearLayout2 = new LinearLayout(MainActivity.this);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            linearLayout2.addView(MainActivity.this.text(this.sectionMode == 0 ? "武器转盘" : "干员转盘", 20.0f, Palette.TEXT, 1), new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout2.addView(MainActivity.this.text("共 " + totalCount() + " " + unit(), 11.0f, Palette.TEXT_DIM, 0));
            linearLayout.addView(linearLayout2);
            this.info = MainActivity.this.text("", 12.0f, Palette.TEXT_DIM, 0);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.topMargin = MainActivity.this.dp(8.0f);
            linearLayout.addView(this.info, layoutParams);
            WheelView wheelView = new WheelView(MainActivity.this);
            this.wheel = wheelView;
            wheelView.setOnSpinnerListener(this);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams2.topMargin = MainActivity.this.dp(4.0f);
            linearLayout.addView(this.wheel, layoutParams2);
            TextView textViewText = MainActivity.this.text("", 14.5f, Palette.ACCENT_INK, 1);
            this.button = textViewText;
            textViewText.setGravity(17);
            this.button.setPadding(MainActivity.this.dp(14.0f), MainActivity.this.dp(13.0f), MainActivity.this.dp(14.0f), MainActivity.this.dp(13.0f));
            this.button.setClickable(true);
            this.button.setFocusable(true);
            this.button.setElevation(MainActivity.this.dp(2.0f));
            this.button.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
                    WheelSection.this.onSpinButtonClick(view);
                }
            });
            this.button.setMinHeight(MainActivity.this.dp(48.0f));
            TextView textViewText2 = MainActivity.this.text("取消抽取", 13.5f, Palette.DANGER, 1);
            this.cancelButton = textViewText2;
            textViewText2.setGravity(17);
            this.cancelButton.setPadding(MainActivity.this.dp(14.0f), MainActivity.this.dp(12.0f), MainActivity.this.dp(14.0f), MainActivity.this.dp(12.0f));
            this.cancelButton.setMinHeight(MainActivity.this.dp(48.0f));
            GradientDrawable gradientDrawableRounded2 = MainActivity.this.rounded(Palette.SURFACE_HIGH, 14.0f);
            gradientDrawableRounded2.setStroke(Math.max(1, MainActivity.this.dp(1.0f)), MainActivity.withAlpha(Palette.DANGER, 150));
            this.cancelButton.setBackground(gradientDrawableRounded2);
            this.cancelButton.setClickable(true);
            this.cancelButton.setFocusable(true);
            this.cancelButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
                    WheelSection.this.onCancelButtonClick(view);
                }
            });
            this.cancelButton.setVisibility(8);
            LinearLayout linearLayout3 = new LinearLayout(MainActivity.this);
            linearLayout3.setOrientation(0);
            linearLayout3.setGravity(16);
            linearLayout3.addView(this.button, new LinearLayout.LayoutParams(0, -2, 1.0f));
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
            layoutParams3.leftMargin = MainActivity.this.dp(8.0f);
            linearLayout3.addView(this.cancelButton, layoutParams3);
            LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams4.topMargin = MainActivity.this.dp(8.0f);
            linearLayout.addView(linearLayout3, layoutParams4);
            LinearLayout linearLayout4 = new LinearLayout(MainActivity.this);
            this.resultCard = linearLayout4;
            linearLayout4.setOrientation(1);
            this.resultCard.setPadding(MainActivity.this.dp(14.0f), MainActivity.this.dp(12.0f), MainActivity.this.dp(14.0f), MainActivity.this.dp(14.0f));
            this.resultCard.setBackground(MainActivity.this.cardBackground(Palette.OUTLINE));
            LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams5.topMargin = MainActivity.this.dp(12.0f);
            linearLayout.addView(this.resultCard, layoutParams5);
            LinearLayout linearLayout5 = new LinearLayout(MainActivity.this);
            linearLayout5.setOrientation(0);
            linearLayout5.setGravity(16);
            View view = new View(MainActivity.this);
            this.resultDot = view;
            view.setBackground(MainActivity.this.dot(Palette.TEXT_FAINT));
            LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(MainActivity.this.dp(9.0f), MainActivity.this.dp(9.0f));
            layoutParams6.rightMargin = MainActivity.this.dp(8.0f);
            linearLayout5.addView(this.resultDot, layoutParams6);
            TextView textViewText3 = MainActivity.this.text("", 11.0f, Palette.TEXT_DIM, 1);
            this.resultLabel = textViewText3;
            textViewText3.setLetterSpacing(0.06f);
            linearLayout5.addView(this.resultLabel, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textViewText4 = MainActivity.this.text("重抽类型", 11.0f, Palette.ACCENT, 1);
            this.resetTypeLink = textViewText4;
            textViewText4.setPadding(MainActivity.this.dp(8.0f), MainActivity.this.dp(4.0f), 0, MainActivity.this.dp(4.0f));
            this.resetTypeLink.setClickable(true);
            this.resetTypeLink.setFocusable(true);
            this.resetTypeLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view2) {
                    WheelSection.this.onRerollTypeClick(view2);
                }
            });
            linearLayout5.addView(this.resetTypeLink);
            TextView textViewText5 = MainActivity.this.text("返回初始转盘", 11.0f, Palette.ACCENT, 1);
            this.returnInitialLink = textViewText5;
            textViewText5.setPadding(MainActivity.this.dp(8.0f), MainActivity.this.dp(4.0f), 0, MainActivity.this.dp(4.0f));
            this.returnInitialLink.setClickable(true);
            this.returnInitialLink.setFocusable(true);
            this.returnInitialLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view2) {
                    WheelSection.this.onReturnInitialClick(view2);
                }
            });
            linearLayout5.addView(this.returnInitialLink);
            setTypeStageLinksVisible(false);
            this.resultCard.addView(linearLayout5);
            this.resultName = MainActivity.this.text("", 22.0f, Palette.TEXT, 1);
            LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-2, -2);
            layoutParams7.topMargin = MainActivity.this.dp(6.0f);
            this.resultCard.addView(this.resultName, layoutParams7);
            this.resultMeta = MainActivity.this.text("", 11.5f, Palette.TEXT_DIM, 0);
            LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-2, -2);
            layoutParams8.topMargin = MainActivity.this.dp(5.0f);
            this.resultCard.addView(this.resultMeta, layoutParams8);
            TextView textViewText6 = MainActivity.this.text("最近抽中", 11.0f, Palette.TEXT_DIM, 1);
            this.historyTitle = textViewText6;
            textViewText6.setLetterSpacing(0.08f);
            this.historyTitle.setVisibility(8);
            LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(-2, -2);
            layoutParams9.topMargin = MainActivity.this.dp(14.0f);
            linearLayout.addView(this.historyTitle, layoutParams9);
            HorizontalScrollView horizontalScrollView = new HorizontalScrollView(MainActivity.this);
            this.historyScroller = horizontalScrollView;
            horizontalScrollView.setHorizontalScrollBarEnabled(false);
            this.historyScroller.setHorizontalFadingEdgeEnabled(false);
            this.historyScroller.setOverScrollMode(2);
            this.historyScroller.setVisibility(8);
            LinearLayout linearLayout6 = new LinearLayout(MainActivity.this);
            this.historyRow = linearLayout6;
            linearLayout6.setOrientation(0);
            this.historyScroller.addView(this.historyRow, new FrameLayout.LayoutParams(-2, -2));
            LinearLayout.LayoutParams layoutParams10 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams10.topMargin = MainActivity.this.dp(6.0f);
            linearLayout.addView(this.historyScroller, layoutParams10);
            resetToTypeStage();
            return linearLayout;
        }
        void onSpinButtonClick(View view) {
            spin();
        }
        void onCancelButtonClick(View view) {
            cancelCurrentSpin();
        }
        void onRerollTypeClick(View view) {
            rerollType();
        }
        void onReturnInitialClick(View view) {
            returnToInitialWheel();
        }

        private void buildTypeItems() {
            this.typeItems.clear();
            for (int i : filters()) {
                int iCountFor = countFor(i);
                if (iCountFor != 0) {
                    this.typeItems.add(new CategoryItem(filterName(i), kindForFilter(i), this.sectionMode == 0 ? 1.0f : iCountFor, i));
                }
            }
        }

        private void resetToTypeStage() {
            this.stage = 0;
            this.selectedFilter = -1;
            this.selectedTypeName = "";
            this.activeItems.clear();
            this.wheel.setItems(this.typeItems);
            boolean zIsEmpty = this.typeItems.isEmpty();
            WheelView wheelView = this.wheel;
            if (zIsEmpty) {
                wheelView.setSpinEnabled(false);
                this.info.setText("当前没有可用选项");
                this.resultLabel.setText("空转盘");
                this.resultLabel.setTextColor(Palette.TEXT_DIM);
                this.resultDot.setBackground(MainActivity.this.dot(Palette.TEXT_FAINT));
                this.resultName.setText("没有启用的" + itemWord());
                this.resultName.setTextColor(Palette.TEXT);
                this.resultMeta.setText("请在开发者模式中添加选项");
                this.resultCard.setBackground(MainActivity.this.cardBackground(Palette.OUTLINE));
                this.button.setText("无可用选项");
                setButtonEnabled(false);
                this.cancelButton.setVisibility(8);
                setTypeStageLinksVisible(false);
                return;
            }
            wheelView.setSpinEnabled(true);
            this.info.setText("第 1 步 · 抽取" + itemWord() + "类型");
            this.resultLabel.setText("第 1 步");
            this.resultLabel.setTextColor(Palette.TEXT_DIM);
            this.resultDot.setBackground(MainActivity.this.dot(Palette.TEXT_FAINT));
            this.resultName.setText("抽取" + itemWord() + "类型");
            this.resultName.setTextColor(Palette.TEXT);
            int i = this.sectionMode;
            TextView textView = this.resultMeta;
            if (i == 0) {
                textView.setText("每个类型概率相同，类型内每把概率相同");
            } else {
                textView.setText("类型按人数加权，保证每位等概率");
            }
            this.resultCard.setBackground(MainActivity.this.cardBackground(Palette.OUTLINE));
            this.button.setText("抽取类型");
            setButtonEnabled(true);
            this.cancelButton.setVisibility(8);
            setTypeStageLinksVisible(false);
        }

        private void setTypeStageLinksVisible(boolean z) {
            int i = z ? 0 : 8;
            this.resetTypeLink.setVisibility(i);
            this.resetTypeLink.setEnabled(z);
            this.returnInitialLink.setVisibility(i);
            this.returnInitialLink.setEnabled(z);
        }

        private void rerollType() {
            MainActivity.this.resetDeveloperTapCounter();
            if (this.stage != 1 || this.wheel.isSpinning()) {
                return;
            }
            resetToTypeStage();
            this.wheel.startSpin();
        }

        private void returnToInitialWheel() {
            MainActivity.this.resetDeveloperTapCounter();
            if (this.stage != 1 || this.wheel.isSpinning()) {
                return;
            }
            resetToTypeStage();
        }

        private void cancelCurrentSpin() {
            MainActivity.this.resetDeveloperTapCounter();
            WheelView wheelView = this.wheel;
            if (wheelView == null || !wheelView.isSpinning()) {
                this.cancelButton.setVisibility(8);
                return;
            }
            int i = this.stage;
            this.wheel.cancelSpin();
            this.cancelButton.setVisibility(8);
            if (i == 0) {
                resetToTypeStage();
                this.resultLabel.setText("已取消抽取");
                this.resultLabel.setTextColor(Palette.DANGER);
                this.resultDot.setBackground(MainActivity.this.dot(Palette.DANGER));
                this.resultName.setText("类型未选定");
                this.resultMeta.setText("点击「抽取类型」重新开始");
                this.resultCard.setBackground(MainActivity.this.cardBackground(MainActivity.withAlpha(Palette.DANGER, 95)));
                return;
            }
            if (i == 1) {
                this.wheel.setItems(this.activeItems);
                this.wheel.setSpinEnabled(true);
                setButtonEnabled(true);
                this.button.setText("抽取" + itemWord());
                this.info.setText("第 2 步 · 抽取" + itemWord());
                setTypeStageLinksVisible(true);
                showTypeCardAfterCancel();
            }
        }

        private void showTypeCardAfterCancel() {
            int iKindColor = Palette.kindColor(kindForFilter(this.selectedFilter));
            this.resultLabel.setText("已取消抽取");
            this.resultLabel.setTextColor(Palette.DANGER);
            this.resultDot.setBackground(MainActivity.this.dot(iKindColor));
            this.resultName.setText(this.selectedTypeName);
            this.resultName.setTextColor(Palette.TEXT);
            this.resultMeta.setText("类型保留 · " + this.activeItems.size() + " " + unit() + " · 点击「抽取" + itemWord() + "」重新抽取");
            this.resultCard.setBackground(MainActivity.this.cardBackground(MainActivity.withAlpha(iKindColor, 125)));
        }

        private void spin() {
            MainActivity.this.resetDeveloperTapCounter();
            WheelView wheelView = this.wheel;
            if (wheelView == null || wheelView.isSpinning()) {
                return;
            }
            if (this.stage == 2) {
                resetToTypeStage();
            }
            int i = this.stage;
            if (i == 0 || i == 1) {
                this.wheel.startSpin();
            }
        }

        @Override // com.dsh.deltawheel.WheelView.OnSpinnerListener
        public void onSpinStarted() {
            MainActivity.this.resetDeveloperTapCounter();
            this.wheel.setSpinEnabled(false);
            setButtonEnabled(false);
            this.button.setText("抽取中…");
            this.cancelButton.setVisibility(0);
            setTypeStageLinksVisible(false);
            int i = this.stage;
            TextView textView = this.resultLabel;
            if (i == 0) {
                textView.setText("第 1 步 · 抽取中");
                this.resultLabel.setTextColor(Palette.ACCENT);
                this.resultDot.setBackground(MainActivity.this.dot(Palette.ACCENT));
                this.resultName.setText("类型转盘正在旋转…");
                this.resultName.setTextColor(Palette.TEXT_DIM);
                this.resultMeta.setText("从 " + this.typeItems.size() + " 个类型中随机抽取");
            } else {
                textView.setText("第 2 步 · 抽取中");
                this.resultLabel.setTextColor(Palette.ACCENT);
                this.resultDot.setBackground(MainActivity.this.dot(Palette.ACCENT));
                this.resultName.setText("转盘正在旋转…");
                this.resultName.setTextColor(Palette.TEXT_DIM);
                this.resultMeta.setText("从 " + this.activeItems.size() + " " + unit() + "中随机抽取");
            }
            this.resultCard.setBackground(MainActivity.this.cardBackground(Palette.OUTLINE));
        }

        @Override // com.dsh.deltawheel.WheelView.OnSpinnerListener
        public void onSpinFinished(int i, WheelItem wheelItem) {
            String str;
            this.cancelButton.setVisibility(8);
            int i2 = this.stage;
            if (i2 == 0) {
                CategoryItem categoryItem = (CategoryItem) wheelItem;
                this.selectedFilter = categoryItem.filter;
                this.selectedTypeName = categoryItem.name;
                this.activeItems.clear();
                this.activeItems.addAll(enabledItemsForFilter(this.selectedFilter));
                this.stage = 1;
                this.wheel.setItems(this.activeItems);
                this.wheel.setSpinEnabled(true);
                setButtonEnabled(true);
                this.button.setText("抽取" + itemWord());
                setTypeStageLinksVisible(true);
                int iKindColor = Palette.kindColor(categoryItem.kind);
                this.resultLabel.setText("第 1 步 · 抽中类型");
                this.resultLabel.setTextColor(Palette.shade(iKindColor, 1.3f));
                this.resultDot.setBackground(MainActivity.this.dot(iKindColor));
                this.resultName.setText(categoryItem.name);
                this.resultName.setTextColor(Palette.TEXT);
                float fTypeWeightTotal = typeWeightTotal();
                double d = (((double) categoryItem.weight) * 100.0d) / ((double) fTypeWeightTotal);
                this.resultMeta.setText(this.activeItems.size() + " " + unit() + " · 类型概率 " + weightText(categoryItem.weight) + "/" + weightText(fTypeWeightTotal) + "（" + String.format(Locale.US, "%.2f", Double.valueOf(d)) + "%）");
                this.resultCard.setBackground(MainActivity.this.cardBackground(MainActivity.withAlpha(iKindColor, 125)));
                TextView textView = this.info;
                StringBuilder sb = new StringBuilder("第 2 步 · 抽取");
                sb.append(itemWord());
                textView.setText(sb.toString());
                this.resultCard.setScaleX(0.97f);
                this.resultCard.setScaleY(0.97f);
                this.resultCard.setAlpha(0.65f);
                this.resultCard.animate().scaleX(1.0f).scaleY(1.0f).alpha(1.0f).setDuration(150L).start();
                return;
            }
            if (i2 == 1) {
                this.stage = 2;
                this.wheel.setSpinEnabled(false);
                setButtonEnabled(true);
                this.button.setText("再抽一次");
                setTypeStageLinksVisible(false);
                int iKindColor2 = Palette.kindColor(wheelItem.kind);
                this.resultLabel.setText("本次抽中");
                this.resultLabel.setTextColor(Palette.shade(iKindColor2, 1.3f));
                this.resultDot.setBackground(MainActivity.this.dot(iKindColor2));
                this.resultName.setText(wheelItem.name);
                this.resultName.setTextColor(Palette.TEXT);
                if (this.sectionMode == 1) {
                    str = wheelItem.type + "干员";
                } else {
                    str = wheelItem.type;
                }
                double dSelectedTypeWeight = selectedTypeWeight() / typeWeightTotal();
                double dActiveWeightTotal = activeWeightTotal();
                double d2 = dActiveWeightTotal > 0.0d ? ((double) wheelItem.weight) / dActiveWeightTotal : 0.0d;
                this.resultMeta.setText(str + " · 权重 " + weightText(wheelItem.weight) + " · 类型内 " + percent(d2) + " · 总概率 " + percent(dSelectedTypeWeight * d2));
                this.resultCard.setBackground(MainActivity.this.cardBackground(MainActivity.withAlpha(iKindColor2, 125)));
                this.info.setText("第 2 步 · 抽取完成");
                this.history.add(0, wheelItem);
                if (this.history.size() > 12) {
                    List<WheelItem> list = this.history;
                    list.remove(list.size() - 1);
                }
                this.historyTitle.setVisibility(0);
                this.historyScroller.setVisibility(0);
                rebuildHistory();
                this.resultCard.setScaleX(0.97f);
                this.resultCard.setScaleY(0.97f);
                this.resultCard.setAlpha(0.65f);
                this.resultCard.animate().scaleX(1.0f).scaleY(1.0f).alpha(1.0f).setDuration(180L).start();
            }
        }

        private void rebuildHistory() {
            this.historyRow.removeAllViews();
            for (WheelItem wheelItem : this.history) {
                SpannableString spannableString = new SpannableString("● " + wheelItem.name);
                spannableString.setSpan(new ForegroundColorSpan(Palette.kindColor(wheelItem.kind)), 0, 1, 33);
                TextView textViewText = MainActivity.this.text(spannableString.toString(), 11.5f, Palette.TEXT, 0);
                textViewText.setText(spannableString);
                textViewText.setPadding(MainActivity.this.dp(10.0f), MainActivity.this.dp(7.0f), MainActivity.this.dp(10.0f), MainActivity.this.dp(7.0f));
                GradientDrawable gradientDrawableRounded = MainActivity.this.rounded(Palette.SURFACE_HIGH, 99.0f);
                gradientDrawableRounded.setStroke(Math.max(1, MainActivity.this.dp(1.0f)), Palette.OUTLINE);
                textViewText.setBackground(gradientDrawableRounded);
                textViewText.setSingleLine(true);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
                if (this.historyRow.getChildCount() > 0) {
                    layoutParams.leftMargin = MainActivity.this.dp(7.0f);
                }
                this.historyRow.addView(textViewText, layoutParams);
            }
        }

        private void setButtonEnabled(boolean z) {
            this.button.setEnabled(z);
            this.button.setClickable(z);
            this.button.setAlpha(z ? 1.0f : 0.62f);
            if (z) {
                this.button.setBackground(MainActivity.this.rounded(Palette.ACCENT, 14.0f));
                this.button.setTextColor(Palette.ACCENT_INK);
            } else {
                GradientDrawable gradientDrawableRounded = MainActivity.this.rounded(Palette.SURFACE_HIGH, 14.0f);
                gradientDrawableRounded.setStroke(Math.max(1, MainActivity.this.dp(1.0f)), Palette.OUTLINE);
                this.button.setBackground(gradientDrawableRounded);
                this.button.setTextColor(Palette.TEXT_FAINT);
            }
        }

        private int[] filters() {
            if (this.sectionMode == 0) {
                return WeaponData.ALL_CATEGORY_FILTERS;
            }
            return OperatorData.CATEGORY_FILTERS;
        }

        private List<WheelItem> enabledItemsForFilter(int i) {
            ArrayList arrayList = new ArrayList();
            int i2 = this.sectionMode;
            MainActivity mainActivity = MainActivity.this;
            if (i2 == 0) {
                for (Weapon weapon : WeaponData.filter(mainActivity.allWeapons, i)) {
                    if (MainActivity.this.enabledWeaponNames.contains(weapon.name)) {
                        arrayList.add(new Weapon(weapon.name, weapon.type, weapon.kind, weightOf(MainActivity.this.weaponWeights, weapon.name)));
                    }
                }
            } else {
                for (Operator operator : OperatorData.filter(mainActivity.allOperators, i)) {
                    if (MainActivity.this.enabledOperatorNames.contains(operator.name)) {
                        arrayList.add(new Operator(operator.name, operator.type, operator.kind, weightOf(MainActivity.this.operatorWeights, operator.name)));
                    }
                }
            }
            return arrayList;
        }

        private int kindForFilter(int i) {
            if (this.sectionMode != 0) {
                if (i == 1) {
                    return 6;
                }
                if (i != 2) {
                    return i != 3 ? 9 : 8;
                }
                return 7;
            }
            switch (i) {
                case 2:
                    return 5;
                case 3:
                    return 4;
                case 4:
                    return 0;
                case 5:
                    return 1;
                case 6:
                    return 2;
                case 7:
                    return 3;
                case 8:
                    return 10;
                case 9:
                    return 11;
                default:
                    return 12;
            }
        }

        private String filterName(int i) {
            if (this.sectionMode == 0) {
                return WeaponData.filterName(i);
            }
            return OperatorData.filterName(i);
        }

        private int countFor(int i) {
            return enabledItemsForFilter(i).size();
        }

        private float typeWeightTotal() {
            Iterator<CategoryItem> it = this.typeItems.iterator();
            float f = 0.0f;
            while (it.hasNext()) {
                f += it.next().weight;
            }
            return Math.max(1.0E-4f, f);
        }

        private float selectedTypeWeight() {
            for (CategoryItem categoryItem : this.typeItems) {
                if (categoryItem.filter == this.selectedFilter) {
                    return categoryItem.weight;
                }
            }
            return 1.0f;
        }

        private float weightOf(Map<String, Float> map, String str) {
            Float f = map.get(str);
            if (f == null) {
                return 1.0f;
            }
            return WheelConfig.clampWeight(f.floatValue());
        }

        private float activeWeightTotal() {
            Iterator<WheelItem> it = this.activeItems.iterator();
            float f = 0.0f;
            while (it.hasNext()) {
                f += it.next().weight;
            }
            return f;
        }

        private String percent(double d) {
            return String.format(Locale.US, "%.2f%%", Double.valueOf(d * 100.0d));
        }

        private String weightText(float f) {
            double d = f;
            if (Math.abs(d - Math.rint(d)) < 0.0010000000474974513d) {
                return String.valueOf((int) Math.rint(d));
            }
            return String.format(Locale.US, "%.1f", Float.valueOf(f));
        }

        private int totalCount() {
            int iCountFor = 0;
            for (int i : filters()) {
                iCountFor += countFor(i);
            }
            return iCountFor;
        }

        private String itemWord() {
            return this.sectionMode == 0 ? "枪械" : "干员";
        }

        private String unit() {
            return this.sectionMode == 0 ? "把" : "位";
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        resetDeveloperTapCounter();
    }

    private void registerBlankAreaTap() {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        int i = this.developerTapCount;
        if (i == 0 || jElapsedRealtime - this.developerTapLastAt > DEVELOPER_TAP_TIMEOUT_MS) {
            this.developerTapCount = 0;
            i = 0;
        }
        this.developerTapLastAt = jElapsedRealtime;
        int i2 = i + 1;
        this.developerTapCount = i2;
        if (i2 >= 10) {
            this.developerTapCount = 0;
            openDeveloperMode();
        }
    }

    private void openDeveloperMode() {
        startActivity(new Intent(this, (Class<?>) DeveloperActivity.class));
    }
    public void resetDeveloperTapCounter() {
        this.developerTapCount = 0;
    }
    public TextView text(String str, float f, int i, int i2) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, f);
        textView.setTextColor(i);
        textView.setTypeface(Typeface.create("sans-serif", i2));
        textView.setIncludeFontPadding(false);
        return textView;
    }
    public GradientDrawable rounded(int i, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setCornerRadius(dp(f));
        gradientDrawable.setColor(i);
        return gradientDrawable;
    }
    public GradientDrawable cardBackground(int i) {
        GradientDrawable gradientDrawableRounded = rounded(Palette.BG, 16.0f);
        gradientDrawableRounded.setStroke(Math.max(1, dp(1.0f)), i);
        return gradientDrawableRounded;
    }
    public GradientDrawable dot(int i) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(i);
        return gradientDrawable;
    }
    public static int withAlpha(int i, int i2) {
        return Color.argb(i2, Color.red(i), Color.green(i), Color.blue(i));
    }
    public int dp(float f) {
        return Math.round(f * this.density);
    }

    @Override
    protected void onDestroy() {
        Iterator<WheelSection> it = this.sections.iterator();
        while (it.hasNext()) {
            it.next().wheel.cancelSpin();
        }
        super.onDestroy();
    }
}
