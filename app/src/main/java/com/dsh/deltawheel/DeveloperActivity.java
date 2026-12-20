package com.dsh.deltawheel;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
public final class DeveloperActivity extends Activity {
    private EditText debugCodeInput;
    private float density;
    private TextView enabledOperatorsMetric;
    private TextView enabledWeaponsMetric;
    private int minSdk;
    private TextView operatorTypeMetric;
    private TextView selfCheckResult;
    private int targetSdk;
    private boolean updatingCheckboxes;
    private long versionCode;
    private TextView weaponTypeMetric;
    private final List<Weapon> allWeapons = WeaponData.createAll();
    private final List<Operator> allOperators = OperatorData.createAll();
    private final Set<String> enabledWeapons = new HashSet();
    private final Set<String> enabledOperators = new HashSet();
    private final Map<String, CheckBox> weaponChecks = new HashMap();
    private final Map<String, CheckBox> operatorChecks = new HashMap();
    private final Map<String, TextView> weaponProbabilityViews = new HashMap();
    private final Map<String, TextView> operatorProbabilityViews = new HashMap();
    private final Map<String, TextView> weaponWeightButtons = new HashMap();
    private final Map<String, TextView> operatorWeightButtons = new HashMap();
    private final Map<String, Float> weaponWeights = new HashMap();
    private final Map<String, Float> operatorWeights = new HashMap();
    private final Map<Integer, TextView> weaponTypeMetaViews = new HashMap();
    private final Map<Integer, TextView> operatorTypeMetaViews = new HashMap();
    private final Map<Integer, TextView> weaponTypeToggleViews = new HashMap();
    private final Map<Integer, TextView> operatorTypeToggleViews = new HashMap();
    private String versionName = "?";

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.density = getResources().getDisplayMetrics().density;
        readPackageInfo();
        this.enabledWeapons.addAll(WheelConfig.getEnabledWeaponNames(this));
        this.enabledOperators.addAll(WheelConfig.getEnabledOperatorNames(this));
        this.weaponWeights.putAll(WheelConfig.getWeaponWeights(this));
        this.operatorWeights.putAll(WheelConfig.getOperatorWeights(this));
        Window window = getWindow();
        window.addFlags(Integer.MIN_VALUE);
        window.setStatusBarColor(Palette.BG);
        window.setNavigationBarColor(Palette.BG);
        window.getDecorView().setSystemUiVisibility(0);
        setContentView(buildContent());
        refreshCalculatedProbabilities();
    }

    private View buildContent() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(2);
        scrollView.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{-15919341, Palette.BG}));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(16.0f), dp(12.0f), dp(16.0f), dp(28.0f));
        scrollView.addView(linearLayout, new FrameLayout.LayoutParams(-1, -2));
        addHeader(linearLayout);
        addOverview(linearLayout);
        addBuildInfo(linearLayout);
        addRootSection(linearLayout, "转盘选项 · 可添加 / 删除");
        addOptionHint(linearLayout);
        addWeaponOptions(linearLayout);
        addOperatorOptions(linearLayout);
        addRootSection(linearLayout, "调试信息与操作");
        addProbabilityCard(linearLayout);
        addDebugCodeCard(linearLayout);
        addActionCard(linearLayout);
        TextView textViewText = text("DEVELOPER MODE · 仅内部调试使用", 10.5f, Palette.TEXT_FAINT, 1);
        textViewText.setLetterSpacing(0.06f);
        textViewText.setGravity(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(18.0f);
        linearLayout.addView(textViewText, layoutParams);
        return scrollView;
    }

    private void addHeader(LinearLayout linearLayout) {
        View view = new View(this);
        view.setBackground(rounded(Palette.ACCENT, 2.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(28.0f), dp(3.0f));
        layoutParams.topMargin = dp(14.0f);
        linearLayout.addView(view, layoutParams);
        TextView textViewText = text("DEBUG / DEVELOPER", 10.0f, Palette.ACCENT, 1);
        textViewText.setLetterSpacing(0.1f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.topMargin = dp(9.0f);
        linearLayout.addView(textViewText, layoutParams2);
        View viewText = text("开发者模式", 30.0f, Palette.TEXT, 1);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams3.topMargin = dp(4.0f);
        linearLayout.addView(viewText, layoutParams3);
        View viewText2 = text("主界面空白处连续点击 10 次进入 · 当前 v" + this.versionName, 11.5f, Palette.TEXT_DIM, 0);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams4.topMargin = dp(7.0f);
        linearLayout.addView(viewText2, layoutParams4);
    }

    private void addOverview(LinearLayout linearLayout) {
        LinearLayout linearLayoutNewCard = newCard();
        addCardTitle(linearLayoutNewCard, "概览", "当前启用的选项数量（实时计算）");
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        this.weaponTypeMetric = addMetric(linearLayout2, "0", "武器类型");
        this.enabledWeaponsMetric = addMetric(linearLayout2, "0", "启用枪械");
        this.operatorTypeMetric = addMetric(linearLayout2, "0", "干员类型");
        this.enabledOperatorsMetric = addMetric(linearLayout2, "0", "干员");
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(4.0f);
        linearLayoutNewCard.addView(linearLayout2, layoutParams);
        addCardToRoot(linearLayout, linearLayoutNewCard);
    }

    private TextView addMetric(LinearLayout linearLayout, String str, String str2) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setGravity(1);
        TextView textViewText = text(str, 22.0f, Palette.ACCENT, 1);
        textViewText.setGravity(1);
        linearLayout2.addView(textViewText);
        TextView textViewText2 = text(str2, 9.5f, Palette.TEXT_DIM, 0);
        textViewText2.setGravity(1);
        linearLayout2.addView(textViewText2);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        return textViewText;
    }

    private void addBuildInfo(LinearLayout linearLayout) {
        LinearLayout linearLayoutNewCard = newCard();
        addCardTitle(linearLayoutNewCard, "构建信息", "版本、运行环境与配置存储");
        addInfoRow(linearLayoutNewCard, "版本", this.versionName + " (code " + this.versionCode + ")");
        addInfoRow(linearLayoutNewCard, "包名", getPackageName());
        addInfoRow(linearLayoutNewCard, "SDK", "min " + this.minSdk + " / target " + this.targetSdk);
        addInfoRow(linearLayoutNewCard, "设备", "Android " + Build.VERSION.RELEASE + " · API " + Build.VERSION.SDK_INT);
        addInfoRow(linearLayoutNewCard, "数据", "国服 · S12 微光 · 截至 2026-12-19");
        addInfoRow(linearLayoutNewCard, "随机源", "java.security.SecureRandom");
        addInfoRow(linearLayoutNewCard, "入口", "主界面空白处连续点击 10 次");
        addCardToRoot(linearLayout, linearLayoutNewCard);
    }

    private void addOptionHint(LinearLayout linearLayout) {
        TextView textViewText = text("勾选即加入转盘，取消勾选即从转盘移除；改动会实时保存，返回主界面后生效。右侧百分比是当前抽中的总概率；已启用项可点「权重」调整 1.0-10.0，步长 0.1。", 11.0f, Palette.TEXT_FAINT, 0);
        textViewText.setLineSpacing(dp(2.0f), 1.0f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(8.0f);
        linearLayout.addView(textViewText, layoutParams);
    }

    private void addWeaponOptions(LinearLayout linearLayout) {
        LinearLayout linearLayoutNewCard = newCard();
        addCardTitle(linearLayoutNewCard, "武器转盘", "范围：全部 " + this.allWeapons.size() + " 把武器（含默认停用类型）");
        for (int i : WeaponData.ALL_CATEGORY_FILTERS) {
            addWeaponTypeGroup(linearLayoutNewCard, i);
        }
        addCardToRoot(linearLayout, linearLayoutNewCard);
    }

    private void addWeaponTypeGroup(LinearLayout linearLayout, final int i) {
        List<Weapon> listFilter = WeaponData.filter(this.allWeapons, i);
        if (listFilter.isEmpty()) {
            return;
        }
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        View view = new View(this);
        view.setBackground(dot(Palette.kindColor(listFilter.get(0).kind)));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(8.0f), dp(8.0f));
        layoutParams.rightMargin = dp(8.0f);
        linearLayout2.addView(view, layoutParams);
        linearLayout2.addView(text(WeaponData.filterName(i), 13.0f, Palette.TEXT, 1), new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewText = text("", 10.5f, Palette.TEXT_DIM, 0);
        linearLayout2.addView(textViewText);
        TextView textViewText2 = text("", 11.0f, Palette.ACCENT, 1);
        textViewText2.setPadding(dp(10.0f), dp(4.0f), 0, dp(4.0f));
        textViewText2.setClickable(true);
        textViewText2.setFocusable(true);
        textViewText2.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view2) {
                DeveloperActivity.this.onWeaponTypeClick(i, view2);
            }
        });
        linearLayout2.addView(textViewText2);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(12.0f);
        linearLayout.addView(linearLayout2, layoutParams2);
        this.weaponTypeMetaViews.put(Integer.valueOf(i), textViewText);
        this.weaponTypeToggleViews.put(Integer.valueOf(i), textViewText2);
        Iterator<Weapon> it = listFilter.iterator();
        while (it.hasNext()) {
            addWeaponItem(linearLayout, it.next());
        }
    }
    void onWeaponTypeClick(int i, View view) {
        toggleWeaponGroup(i);
    }

    private void addWeaponItem(LinearLayout linearLayout, final Weapon weapon) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(dp(8.0f), 0, 0, 0);
        CheckBox checkBoxNewCheckBox = newCheckBox(weapon.name, this.enabledWeapons.contains(weapon.name));
        checkBoxNewCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                DeveloperActivity.this.onWeaponCheckedChanged(weapon, compoundButton, z);
            }
        });
        linearLayout2.addView(checkBoxNewCheckBox, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewText = text("", 11.0f, Palette.TEXT_DIM, 0);
        textViewText.setGravity(8388613);
        linearLayout2.addView(textViewText);
        TextView textViewNewWeightButton = newWeightButton(weapon.name, true);
        linearLayout2.addView(textViewNewWeightButton, weightButtonLayout());
        linearLayout.addView(linearLayout2);
        this.weaponChecks.put(weapon.name, checkBoxNewCheckBox);
        this.weaponProbabilityViews.put(weapon.name, textViewText);
        this.weaponWeightButtons.put(weapon.name, textViewNewWeightButton);
    }
    void onWeaponCheckedChanged(Weapon weapon, CompoundButton compoundButton, boolean z) {
        if (this.updatingCheckboxes) {
            return;
        }
        Set<String> set = this.enabledWeapons;
        if (z) {
            set.add(weapon.name);
        } else {
            set.remove(weapon.name);
        }
        saveAndRefresh();
    }

    private void addOperatorOptions(LinearLayout linearLayout) {
        LinearLayout linearLayoutNewCard = newCard();
        addCardTitle(linearLayoutNewCard, "干员转盘", "范围：全部 18 位干员");
        for (int i : OperatorData.CATEGORY_FILTERS) {
            addOperatorTypeGroup(linearLayoutNewCard, i);
        }
        addCardToRoot(linearLayout, linearLayoutNewCard);
    }

    private void addOperatorTypeGroup(LinearLayout linearLayout, final int i) {
        List<Operator> listFilter = OperatorData.filter(this.allOperators, i);
        if (listFilter.isEmpty()) {
            return;
        }
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        View view = new View(this);
        view.setBackground(dot(Palette.kindColor(listFilter.get(0).kind)));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(8.0f), dp(8.0f));
        layoutParams.rightMargin = dp(8.0f);
        linearLayout2.addView(view, layoutParams);
        linearLayout2.addView(text(OperatorData.filterName(i), 13.0f, Palette.TEXT, 1), new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewText = text("", 10.5f, Palette.TEXT_DIM, 0);
        linearLayout2.addView(textViewText);
        TextView textViewText2 = text("", 11.0f, Palette.ACCENT, 1);
        textViewText2.setPadding(dp(10.0f), dp(4.0f), 0, dp(4.0f));
        textViewText2.setClickable(true);
        textViewText2.setFocusable(true);
        textViewText2.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view2) {
                DeveloperActivity.this.onOperatorTypeClick(i, view2);
            }
        });
        linearLayout2.addView(textViewText2);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(12.0f);
        linearLayout.addView(linearLayout2, layoutParams2);
        this.operatorTypeMetaViews.put(Integer.valueOf(i), textViewText);
        this.operatorTypeToggleViews.put(Integer.valueOf(i), textViewText2);
        Iterator<Operator> it = listFilter.iterator();
        while (it.hasNext()) {
            addOperatorItem(linearLayout, it.next());
        }
    }
    void onOperatorTypeClick(int i, View view) {
        toggleOperatorGroup(i);
    }

    private void addOperatorItem(LinearLayout linearLayout, final Operator operator) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(dp(8.0f), 0, 0, 0);
        CheckBox checkBoxNewCheckBox = newCheckBox(operator.name, this.enabledOperators.contains(operator.name));
        checkBoxNewCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                DeveloperActivity.this.onOperatorCheckedChanged(operator, compoundButton, z);
            }
        });
        linearLayout2.addView(checkBoxNewCheckBox, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewText = text("", 11.0f, Palette.TEXT_DIM, 0);
        textViewText.setGravity(8388613);
        linearLayout2.addView(textViewText);
        TextView textViewNewWeightButton = newWeightButton(operator.name, false);
        linearLayout2.addView(textViewNewWeightButton, weightButtonLayout());
        linearLayout.addView(linearLayout2);
        this.operatorChecks.put(operator.name, checkBoxNewCheckBox);
        this.operatorProbabilityViews.put(operator.name, textViewText);
        this.operatorWeightButtons.put(operator.name, textViewNewWeightButton);
    }
    void onOperatorCheckedChanged(Operator operator, CompoundButton compoundButton, boolean z) {
        if (this.updatingCheckboxes) {
            return;
        }
        Set<String> set = this.enabledOperators;
        if (z) {
            set.add(operator.name);
        } else {
            set.remove(operator.name);
        }
        saveAndRefresh();
    }

    private TextView newWeightButton(final String str, final boolean z) {
        TextView textViewText = text("权重 1.0", 9.5f, Palette.ACCENT, 1);
        textViewText.setGravity(17);
        textViewText.setPadding(dp(7.0f), dp(4.0f), dp(7.0f), dp(4.0f));
        textViewText.setClickable(true);
        textViewText.setFocusable(true);
        GradientDrawable gradientDrawableRounded = rounded(Palette.SURFACE_HIGH, 8.0f);
        gradientDrawableRounded.setStroke(Math.max(1, dp(1.0f)), withAlpha(Palette.ACCENT, 120));
        textViewText.setBackground(gradientDrawableRounded);
        textViewText.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                DeveloperActivity.this.onWeightClick(str, z, view);
            }
        });
        return textViewText;
    }
    void onWeightClick(String str, boolean z, View view) {
        openWeightDialog(str, z);
    }

    private LinearLayout.LayoutParams weightButtonLayout() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = dp(6.0f);
        return layoutParams;
    }
    public String weightText(float f) {
        return String.format(Locale.US, "%.1f", Float.valueOf(WheelConfig.clampWeight(f)));
    }

    private float weightFor(Map<String, Float> map, String str) {
        Float f = map.get(str);
        if (f == null) {
            return 1.0f;
        }
        return WheelConfig.clampWeight(f.floatValue());
    }

    private void openWeightDialog(final String str, boolean z) {
        final Map<String, Float> map;
        Set<String> set;
        if (z) {
            map = this.weaponWeights;
            set = this.enabledWeapons;
        } else {
            map = this.operatorWeights;
            set = this.enabledOperators;
        }
        if (set.contains(str)) {
            float fWeightFor = weightFor(map, str);
            final float[] fArr = {fWeightFor};
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(dp(22.0f), dp(8.0f), dp(22.0f), dp(4.0f));
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            TextView textViewText = text("−", 24.0f, Palette.ACCENT, 1);
            textViewText.setGravity(17);
            textViewText.setPadding(dp(14.0f), dp(4.0f), dp(14.0f), dp(4.0f));
            textViewText.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
                    DeveloperActivity.decreaseWeight(view);
                }
            });
            final TextView textViewText2 = text(weightText(fWeightFor), 30.0f, Palette.TEXT, 1);
            textViewText2.setGravity(17);
            textViewText2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textViewText3 = text("+", 24.0f, Palette.ACCENT, 1);
            textViewText3.setGravity(17);
            textViewText3.setPadding(dp(14.0f), dp(4.0f), dp(14.0f), dp(4.0f));
            textViewText3.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
                    DeveloperActivity.increaseWeight(view);
                }
            });
            linearLayout2.addView(textViewText);
            linearLayout2.addView(textViewText2);
            linearLayout2.addView(textViewText3);
            linearLayout.addView(linearLayout2);
            SeekBar seekBar = new SeekBar(this);
            seekBar.setMax(90);
            seekBar.setProgress(Math.round((fWeightFor - 1.0f) * 10.0f));
            textViewText.setTag(seekBar);
            textViewText3.setTag(seekBar);
            linearLayout.addView(seekBar);
            TextView textViewText4 = text("范围 1.0 - 10.0，步长 0.1；数值越大，该类型内转盘扇区越大。", 10.5f, Palette.TEXT_DIM, 0);
            textViewText4.setPadding(0, dp(4.0f), 0, 0);
            linearLayout.addView(textViewText4);
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onStartTrackingTouch(SeekBar seekBar2) {
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar2) {
                }

                @Override
                public void onProgressChanged(SeekBar seekBar2, int i, boolean z2) {
                    float f = (i / 10.0f) + 1.0f;
                    fArr[0] = f;
                    textViewText2.setText(DeveloperActivity.this.weightText(f));
                }
            });
            new AlertDialog.Builder(this).setTitle("调整权重 · " + str).setView(linearLayout).setNegativeButton("取消", (DialogInterface.OnClickListener) null).setPositiveButton("确定", new DialogInterface.OnClickListener() {
                @Override
                public final void onClick(DialogInterface dialogInterface, int i) {
                    DeveloperActivity.this.onWeightDialogConfirm(map, str, fArr, dialogInterface, i);
                }
            }).show();
        }
    }

    static void decreaseWeight(View view) {
        SeekBar seekBar = (SeekBar) view.getTag();
        seekBar.setProgress(Math.max(0, seekBar.getProgress() - 1));
    }

    static void increaseWeight(View view) {
        SeekBar seekBar = (SeekBar) view.getTag();
        seekBar.setProgress(Math.min(90, seekBar.getProgress() + 1));
    }
    void onWeightDialogConfirm(Map map, String str, float[] fArr, DialogInterface dialogInterface, int i) {
        map.put(str, Float.valueOf(WheelConfig.clampWeight(fArr[0])));
        WheelConfig.saveWeights(this, this.weaponWeights, this.operatorWeights);
        markConfigChanged();
        refreshCalculatedProbabilities();
    }

    private CheckBox newCheckBox(String str, boolean z) {
        CheckBox checkBox = new CheckBox(this);
        checkBox.setText(str);
        checkBox.setTextSize(2, 12.5f);
        checkBox.setTextColor(Palette.TEXT);
        checkBox.setChecked(z);
        checkBox.setMinHeight(0);
        checkBox.setMinimumHeight(0);
        checkBox.setPadding(0, dp(2.0f), 0, dp(2.0f));
        checkBox.setButtonTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[0]}, new int[]{Palette.ACCENT, Palette.TEXT_DIM}));
        return checkBox;
    }

    private void toggleWeaponGroup(int i) {
        boolean z;
        List<Weapon> listFilter = WeaponData.filter(this.allWeapons, i);
        Iterator<Weapon> it = listFilter.iterator();
        while (true) {
            if (!it.hasNext()) {
                z = true;
                break;
            }
            if (!this.enabledWeapons.contains(it.next().name)) {
                z = false;
                break;
            }
        }
        for (Weapon weapon : listFilter) {
            Set<String> set = this.enabledWeapons;
            if (z) {
                set.remove(weapon.name);
            } else {
                set.add(weapon.name);
            }
        }
        saveAndRefresh();
    }

    private void toggleOperatorGroup(int i) {
        boolean z;
        List<Operator> listFilter = OperatorData.filter(this.allOperators, i);
        Iterator<Operator> it = listFilter.iterator();
        while (true) {
            if (!it.hasNext()) {
                z = true;
                break;
            }
            if (!this.enabledOperators.contains(it.next().name)) {
                z = false;
                break;
            }
        }
        for (Operator operator : listFilter) {
            Set<String> set = this.enabledOperators;
            if (z) {
                set.remove(operator.name);
            } else {
                set.add(operator.name);
            }
        }
        saveAndRefresh();
    }

    private void saveAndRefresh() {
        WheelConfig.save(this, this.enabledWeapons, this.enabledOperators);
        markConfigChanged();
        refreshCalculatedProbabilities();
    }

    private void markConfigChanged() {
        TextView textView = this.selfCheckResult;
        if (textView != null) {
            textView.setText("配置已修改并保存；返回主界面后转盘会按新配置重建。");
            this.selfCheckResult.setTextColor(Palette.ACCENT);
        }
    }

    private void refreshCalculatedProbabilities() {
        String str;
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        int i = 0;
        int i2 = 0;
        for (int i3 : WeaponData.ALL_CATEGORY_FILTERS) {
            float fWeightFor = 0.0f;
            int i4 = 0;
            for (Weapon weapon : WeaponData.filter(this.allWeapons, i3)) {
                if (this.enabledWeapons.contains(weapon.name)) {
                    i4++;
                    fWeightFor += weightFor(this.weaponWeights, weapon.name);
                }
            }
            map.put(Integer.valueOf(i3), Integer.valueOf(i4));
            map2.put(Integer.valueOf(i3), Float.valueOf(fWeightFor));
            if (i4 > 0) {
                i++;
            }
            i2 += i4;
        }
        HashMap map3 = new HashMap();
        HashMap map4 = new HashMap();
        int[] iArr = OperatorData.CATEGORY_FILTERS;
        int length = iArr.length;
        int i5 = 0;
        int i6 = 0;
        int i7 = 0;
        while (i5 < length) {
            int i8 = iArr[i5];
            int i9 = 0;
            float fWeightFor2 = 0.0f;
            for (Operator operator : OperatorData.filter(this.allOperators, i8)) {
                int[] iArr2 = iArr;
                if (this.enabledOperators.contains(operator.name)) {
                    i9++;
                    fWeightFor2 += weightFor(this.operatorWeights, operator.name);
                }
                iArr = iArr2;
            }
            int[] iArr3 = iArr;
            map3.put(Integer.valueOf(i8), Integer.valueOf(i9));
            map4.put(Integer.valueOf(i8), Float.valueOf(fWeightFor2));
            if (i9 > 0) {
                i6++;
            }
            i7 += i9;
            i5++;
            iArr = iArr3;
        }
        this.updatingCheckboxes = true;
        this.weaponTypeMetric.setText(String.valueOf(i));
        this.enabledWeaponsMetric.setText(String.valueOf(i2));
        this.operatorTypeMetric.setText(String.valueOf(i6));
        this.enabledOperatorsMetric.setText(String.valueOf(i7));
        double d = i > 0 ? 1.0d / ((double) i) : 0.0d;
        int[] iArr4 = WeaponData.ALL_CATEGORY_FILTERS;
        int length2 = iArr4.length;
        int i10 = 0;
        while (true) {
            int[] iArr5 = iArr4;
            str = " · 未进入";
            double d2 = d;
            if (i10 >= length2) {
                break;
            }
            int i11 = iArr5[i10];
            int i12 = length2;
            List<Weapon> listFilter = WeaponData.filter(this.allWeapons, i11);
            int iIntValue = ((Integer) map.get(Integer.valueOf(i11))).intValue();
            HashMap map5 = map;
            float fFloatValue = ((Float) map2.get(Integer.valueOf(i11))).floatValue();
            boolean z = iIntValue == listFilter.size();
            HashMap map6 = map2;
            TextView textView = this.weaponTypeMetaViews.get(Integer.valueOf(i11));
            if (textView != null) {
                if (iIntValue > 0) {
                    textView.setText(iIntValue + "/" + listFilter.size() + " 已启用 · 类型概率 1/" + i);
                    textView.setTextColor(Palette.TEXT_DIM);
                } else {
                    textView.setText("0/" + listFilter.size() + " · 未进入");
                    textView.setTextColor(Palette.TEXT_FAINT);
                }
            }
            TextView textView2 = this.weaponTypeToggleViews.get(Integer.valueOf(i11));
            if (textView2 != null) {
                textView2.setText(z ? "清空" : "全选");
            }
            for (Weapon weapon2 : listFilter) {
                boolean zContains = this.enabledWeapons.contains(weapon2.name);
                CheckBox checkBox = this.weaponChecks.get(weapon2.name);
                if (checkBox != null) {
                    checkBox.setChecked(zContains);
                }
                TextView textView3 = this.weaponProbabilityViews.get(weapon2.name);
                if (textView3 != null) {
                    if (zContains && iIntValue > 0 && i > 0 && fFloatValue > 0.0f) {
                        textView3.setText(percent(((double) (weightFor(this.weaponWeights, weapon2.name) / fFloatValue)) * d2));
                        textView3.setTextColor(Palette.TEXT);
                    } else {
                        textView3.setText("未启用");
                        textView3.setTextColor(Palette.TEXT_FAINT);
                    }
                }
                TextView textView4 = this.weaponWeightButtons.get(weapon2.name);
                if (textView4 != null) {
                    textView4.setText("权重 " + weightText(weightFor(this.weaponWeights, weapon2.name)));
                    textView4.setEnabled(zContains);
                    textView4.setAlpha(zContains ? 1.0f : 0.42f);
                }
                iIntValue = iIntValue;
            }
            i10++;
            iArr4 = iArr5;
            d = d2;
            length2 = i12;
            map = map5;
            map2 = map6;
        }
        int[] iArr6 = OperatorData.CATEGORY_FILTERS;
        int length3 = iArr6.length;
        int i13 = 0;
        while (i13 < length3) {
            int i14 = iArr6[i13];
            List<Operator> listFilter2 = OperatorData.filter(this.allOperators, i14);
            int iIntValue2 = ((Integer) map3.get(Integer.valueOf(i14))).intValue();
            int[] iArr7 = iArr6;
            float fFloatValue2 = ((Float) map4.get(Integer.valueOf(i14))).floatValue();
            boolean z2 = iIntValue2 == listFilter2.size();
            int i15 = length3;
            double d3 = i7 > 0 ? ((double) iIntValue2) / ((double) i7) : 0.0d;
            TextView textView5 = this.operatorTypeMetaViews.get(Integer.valueOf(i14));
            if (textView5 != null) {
                if (iIntValue2 > 0) {
                    textView5.setText(iIntValue2 + "/" + listFilter2.size() + " 已启用 · 类型概率 " + iIntValue2 + "/" + i7);
                    textView5.setTextColor(Palette.TEXT_DIM);
                } else {
                    textView5.setText("0/" + listFilter2.size() + str);
                    textView5.setTextColor(Palette.TEXT_FAINT);
                }
            }
            TextView textView6 = this.operatorTypeToggleViews.get(Integer.valueOf(i14));
            if (textView6 != null) {
                textView6.setText(z2 ? "清空" : "全选");
            }
            for (Operator operator2 : listFilter2) {
                boolean zContains2 = this.enabledOperators.contains(operator2.name);
                CheckBox checkBox2 = this.operatorChecks.get(operator2.name);
                if (checkBox2 != null) {
                    checkBox2.setChecked(zContains2);
                }
                TextView textView7 = this.operatorProbabilityViews.get(operator2.name);
                if (textView7 != null) {
                    if (zContains2 && i7 > 0 && fFloatValue2 > 0.0f) {
                        textView7.setText(percent(((double) (weightFor(this.operatorWeights, operator2.name) / fFloatValue2)) * d3));
                        textView7.setTextColor(Palette.TEXT);
                    } else {
                        textView7.setText("未启用");
                        textView7.setTextColor(Palette.TEXT_FAINT);
                    }
                }
                TextView textView8 = this.operatorWeightButtons.get(operator2.name);
                if (textView8 != null) {
                    textView8.setText("权重 " + weightText(weightFor(this.operatorWeights, operator2.name)));
                    textView8.setEnabled(zContains2);
                    textView8.setAlpha(zContains2 ? 1.0f : 0.42f);
                }
                str = str;
                i13 = i13;
            }
            iArr6 = iArr7;
            length3 = i15;
            i13++;
            map3 = map3;
        }
        this.updatingCheckboxes = false;
    }

    private String percent(double d) {
        return String.format(Locale.US, "%.2f%%", Double.valueOf(d * 100.0d));
    }

    private void addProbabilityCard(LinearLayout linearLayout) {
        LinearLayout linearLayoutNewCard = newCard();
        addCardTitle(linearLayoutNewCard, "概率计算规则", "每一项右侧显示的是当前配置下的总概率");
        addInfoRow(linearLayoutNewCard, "武器类型", "所有已启用类型等权，若类型数为 K，则每类 1/K");
        addInfoRow(linearLayoutNewCard, "武器条目", "类型内权重 w/Σw；单把总概率 (1/K)×(w/Σw)");
        addInfoRow(linearLayoutNewCard, "干员类型", "按当前启用人数加权，类型概率 n/N");
        addInfoRow(linearLayoutNewCard, "干员条目", "类型内权重 w/Σw；每位总概率 (n/N)×(w/Σw)");
        addInfoRow(linearLayoutNewCard, "权重", "1.0 - 10.0，步长 0.1；权重越大扇区面积越大；未勾选项不可调");
        addInfoRow(linearLayoutNewCard, "取消抽取", "中断当前旋转并丢弃本次结果，不写入记录");
        addCardToRoot(linearLayout, linearLayoutNewCard);
    }

    private void addDebugCodeCard(LinearLayout linearLayout) {
        LinearLayout linearLayoutNewCard = newCard();
        addCardTitle(linearLayoutNewCard, "调试码", "跨设备分享当前转盘配置（启用项 + 权重）");
        TextView textViewText = text("点击「生成调试码」会按当前勾选与权重生成一个校验码并复制到剪贴板；在另一台设备的开发者模式中粘贴后点「导入调试码」即可直接使用。", 11.0f, Palette.TEXT_FAINT, 0);
        textViewText.setLineSpacing(dp(2.0f), 1.0f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(8.0f);
        linearLayoutNewCard.addView(textViewText, layoutParams);
        EditText editText = new EditText(this);
        this.debugCodeInput = editText;
        editText.setInputType(655361);
        this.debugCodeInput.setSingleLine(false);
        this.debugCodeInput.setMinLines(3);
        this.debugCodeInput.setMaxLines(6);
        this.debugCodeInput.setGravity(8388659);
        this.debugCodeInput.setTypeface(Typeface.MONOSPACE);
        this.debugCodeInput.setTextSize(2, 10.5f);
        this.debugCodeInput.setTextColor(Palette.TEXT);
        this.debugCodeInput.setHintTextColor(Palette.TEXT_FAINT);
        this.debugCodeInput.setHint("粘贴 DFW1-... 调试码，或先点击下方生成");
        this.debugCodeInput.setPadding(dp(10.0f), dp(8.0f), dp(10.0f), dp(8.0f));
        GradientDrawable gradientDrawableRounded = rounded(Palette.SURFACE_HIGH, 12.0f);
        gradientDrawableRounded.setStroke(Math.max(1, dp(1.0f)), Palette.OUTLINE);
        this.debugCodeInput.setBackground(gradientDrawableRounded);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(10.0f);
        linearLayoutNewCard.addView(this.debugCodeInput, layoutParams2);
        addActionButton(linearLayoutNewCard, "生成调试码", false, new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                DeveloperActivity.this.onGenerateDebugCodeClick(view);
            }
        });
        addActionButton(linearLayoutNewCard, "导入调试码", false, new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                DeveloperActivity.this.onImportDebugCodeClick(view);
            }
        });
        addCardToRoot(linearLayout, linearLayoutNewCard);
    }
    void onGenerateDebugCodeClick(View view) {
        generateDebugCode();
    }
    void onImportDebugCodeClick(View view) {
        importDebugCode();
    }

    private void generateDebugCode() {
        if (this.debugCodeInput != null) {
            String strEncode = WheelCodec.encode(this.enabledWeapons, this.enabledOperators, this.weaponWeights, this.operatorWeights);
            this.debugCodeInput.setText(strEncode);
            this.debugCodeInput.setSelection(strEncode.length());
            ClipboardManager clipboardManager = (ClipboardManager) getSystemService("clipboard");
            if (clipboardManager != null) {
                clipboardManager.setPrimaryClip(ClipData.newPlainText("delta-wheel-code", strEncode));
            }
            Toast.makeText(this, "调试码已生成并复制", 0).show();
        }
    }

    private void importDebugCode() {
        EditText editText = this.debugCodeInput;
        if (editText != null) {
            try {
                WheelCodec.Decoded decodedDecode = WheelCodec.decode(editText.getText().toString());
                this.enabledWeapons.clear();
                this.enabledWeapons.addAll(decodedDecode.enabledWeapons);
                this.enabledOperators.clear();
                this.enabledOperators.addAll(decodedDecode.enabledOperators);
                this.weaponWeights.clear();
                this.weaponWeights.putAll(decodedDecode.weaponWeights);
                this.operatorWeights.clear();
                this.operatorWeights.putAll(decodedDecode.operatorWeights);
                WheelConfig.save(this, this.enabledWeapons, this.enabledOperators);
                WheelConfig.saveWeights(this, this.weaponWeights, this.operatorWeights);
                markConfigChanged();
                refreshCalculatedProbabilities();
                Toast.makeText(this, "调试码导入成功", 0).show();
            } catch (IllegalArgumentException e) {
                String message = e.getMessage();
                if (message == null || message.isEmpty()) {
                    message = "调试码无效";
                }
                Toast.makeText(this, "导入失败：" + message, 0).show();
                TextView textView = this.selfCheckResult;
                if (textView != null) {
                    textView.setText("导入失败：" + message);
                    this.selfCheckResult.setTextColor(Palette.DANGER);
                }
            }
        }
    }

    private void addActionCard(LinearLayout linearLayout) {
        LinearLayout linearLayoutNewCard = newCard();
        addCardTitle(linearLayoutNewCard, "调试操作", "自检、恢复与导出");
        TextView textViewText = text("尚未运行数据自检", 11.0f, Palette.TEXT_DIM, 0);
        this.selfCheckResult = textViewText;
        textViewText.setLineSpacing(dp(2.0f), 1.0f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(8.0f);
        linearLayoutNewCard.addView(this.selfCheckResult, layoutParams);
        addActionButton(linearLayoutNewCard, "运行数据自检", false, new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                DeveloperActivity.this.onRunSelfCheckClick(view);
            }
        });
        addActionButton(linearLayoutNewCard, "全部启用（" + this.allWeapons.size() + " 枪 / " + this.allOperators.size() + " 干员）", false, new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                DeveloperActivity.this.onEnableAllClick(view);
            }
        });
        addActionButton(linearLayoutNewCard, "恢复默认（" + WheelConfig.defaultWeaponNames().size() + " 枪 / " + this.allOperators.size() + " 干员 / 权重 1.0）", false, new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                DeveloperActivity.this.onResetDefaultsClick(view);
            }
        });
        addActionButton(linearLayoutNewCard, "复制调试报告", false, new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                DeveloperActivity.this.onCopyDebugReportClick(view);
            }
        });
        addActionButton(linearLayoutNewCard, "返回主界面", true, new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                DeveloperActivity.this.onBackToMainClick(view);
            }
        });
        addCardToRoot(linearLayout, linearLayoutNewCard);
    }
    void onRunSelfCheckClick(View view) {
        String strRunSelfCheck = runSelfCheck();
        this.selfCheckResult.setText(strRunSelfCheck);
        this.selfCheckResult.setTextColor(Palette.TEXT);
        Toast.makeText(this, strRunSelfCheck, 0).show();
    }
    void onEnableAllClick(View view) {
        enableAll();
    }
    void onResetDefaultsClick(View view) {
        resetDefaults();
    }
    void onCopyDebugReportClick(View view) {
        copyDebugReport();
    }
    void onBackToMainClick(View view) {
        finish();
    }

    private void addActionButton(LinearLayout linearLayout, String str, boolean z, View.OnClickListener onClickListener) {
        TextView textViewText = text(str, 14.0f, z ? Palette.ACCENT_INK : Palette.TEXT, 1);
        textViewText.setGravity(17);
        textViewText.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(12.0f));
        textViewText.setClickable(true);
        textViewText.setFocusable(true);
        if (z) {
            textViewText.setBackground(rounded(Palette.ACCENT, 14.0f));
        } else {
            GradientDrawable gradientDrawableRounded = rounded(Palette.SURFACE_HIGH, 14.0f);
            gradientDrawableRounded.setStroke(Math.max(1, dp(1.0f)), Palette.OUTLINE);
            textViewText.setBackground(gradientDrawableRounded);
        }
        textViewText.setOnClickListener(onClickListener);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(9.0f);
        linearLayout.addView(textViewText, layoutParams);
    }

    private void enableAll() {
        this.enabledWeapons.clear();
        Iterator<Weapon> it = this.allWeapons.iterator();
        while (it.hasNext()) {
            this.enabledWeapons.add(it.next().name);
        }
        this.enabledOperators.clear();
        Iterator<Operator> it2 = this.allOperators.iterator();
        while (it2.hasNext()) {
            this.enabledOperators.add(it2.next().name);
        }
        saveAndRefresh();
    }

    private void resetDefaults() {
        this.enabledWeapons.clear();
        this.enabledWeapons.addAll(WheelConfig.defaultWeaponNames());
        this.enabledOperators.clear();
        this.enabledOperators.addAll(WheelConfig.defaultOperatorNames());
        this.weaponWeights.clear();
        Iterator<Weapon> it = this.allWeapons.iterator();
        while (it.hasNext()) {
            this.weaponWeights.put(it.next().name, Float.valueOf(1.0f));
        }
        this.operatorWeights.clear();
        Iterator<Operator> it2 = this.allOperators.iterator();
        while (it2.hasNext()) {
            this.operatorWeights.put(it2.next().name, Float.valueOf(1.0f));
        }
        WheelConfig.saveWeights(this, this.weaponWeights, this.operatorWeights);
        saveAndRefresh();
    }

    private String runSelfCheck() {
        double d;
        float f;
        double d2;
        ArrayList arrayList = new ArrayList();
        HashSet hashSet = new HashSet();
        for (Weapon weapon : this.allWeapons) {
            if (!hashSet.add(weapon.name)) {
                arrayList.add("原始武器重名: " + weapon.name);
            }
        }
        HashSet hashSet2 = new HashSet();
        for (Operator operator : this.allOperators) {
            if (!hashSet2.add(operator.name)) {
                arrayList.add("原始干员重名: " + operator.name);
            }
        }
        for (String str : this.enabledWeapons) {
            if (!hashSet.contains(str)) {
                arrayList.add("未知武器配置: " + str);
            }
        }
        for (String str2 : this.enabledOperators) {
            if (!hashSet2.contains(str2)) {
                arrayList.add("未知干员配置: " + str2);
            }
        }
        int i = 0;
        int i2 = 0;
        for (int i3 : WeaponData.ALL_CATEGORY_FILTERS) {
            int i4 = 0;
            for (Weapon weapon2 : WeaponData.filter(this.allWeapons, i3)) {
                if (this.enabledWeapons.contains(weapon2.name)) {
                    i4++;
                    weightFor(this.weaponWeights, weapon2.name);
                }
            }
            i2 += i4;
            if (i4 > 0) {
                i++;
            }
        }
        if (i > 0) {
            double dWeightFor = 0.0d;
            d = 1.0E-6d;
            for (int i5 : WeaponData.ALL_CATEGORY_FILTERS) {
                float fWeightFor = 0.0f;
                int i6 = 0;
                for (Weapon weapon3 : WeaponData.filter(this.allWeapons, i5)) {
                    if (this.enabledWeapons.contains(weapon3.name)) {
                        i6++;
                        fWeightFor += weightFor(this.weaponWeights, weapon3.name);
                    }
                }
                if (i6 != 0 && fWeightFor > 0.0f) {
                    for (Weapon weapon4 : WeaponData.filter(this.allWeapons, i5)) {
                        if (this.enabledWeapons.contains(weapon4.name)) {
                            dWeightFor += (1.0d / ((double) i)) * ((double) (weightFor(this.weaponWeights, weapon4.name) / fWeightFor));
                        }
                    }
                }
            }
            f = 0.0f;
            d2 = 1.0d;
            if (Math.abs(dWeightFor - 1.0d) > 1.0E-6d) {
                arrayList.add("武器概率和不为 1: " + dWeightFor);
            }
        } else {
            d = 1.0E-6d;
            f = 0.0f;
            d2 = 1.0d;
        }
        int i7 = 0;
        int i8 = 0;
        for (int i9 : OperatorData.CATEGORY_FILTERS) {
            Iterator<Operator> it = OperatorData.filter(this.allOperators, i9).iterator();
            int i10 = 0;
            while (it.hasNext()) {
                if (this.enabledOperators.contains(it.next().name)) {
                    i10++;
                }
            }
            i7 += i10;
            if (i10 > 0) {
                i8++;
            }
        }
        if (i7 > 0) {
            int[] iArr = OperatorData.CATEGORY_FILTERS;
            int length = iArr.length;
            int i11 = 0;
            double dWeightFor2 = 0.0d;
            while (i11 < length) {
                int i12 = iArr[i11];
                float fWeightFor2 = f;
                int i13 = 0;
                for (Operator operator2 : OperatorData.filter(this.allOperators, i12)) {
                    double d3 = d;
                    int[] iArr2 = iArr;
                    int i14 = length;
                    if (this.enabledOperators.contains(operator2.name)) {
                        i13++;
                        fWeightFor2 += weightFor(this.operatorWeights, operator2.name);
                    }
                    iArr = iArr2;
                    length = i14;
                    d = d3;
                }
                int i15 = length;
                double d4 = d;
                int[] iArr3 = iArr;
                if (i13 != 0 && fWeightFor2 > f) {
                    double d5 = ((double) i13) / ((double) i7);
                    for (Operator operator3 : OperatorData.filter(this.allOperators, i12)) {
                        if (this.enabledOperators.contains(operator3.name)) {
                            dWeightFor2 += ((double) (weightFor(this.operatorWeights, operator3.name) / fWeightFor2)) * d5;
                        }
                    }
                }
                i11++;
                iArr = iArr3;
                length = i15;
                d = d4;
            }
            if (Math.abs(dWeightFor2 - d2) > d) {
                arrayList.add("干员概率和不为 1: " + dWeightFor2);
            }
        }
        for (Float f2 : this.weaponWeights.values()) {
            if (f2 == null || f2.floatValue() < 1.0f || f2.floatValue() > 10.0f) {
                arrayList.add("武器权重超出 1.0-10.0");
                break;
            }
        }
        for (Float f3 : this.operatorWeights.values()) {
            if (f3 == null || f3.floatValue() < 1.0f || f3.floatValue() > 10.0f) {
                arrayList.add("干员权重超出 1.0-10.0");
                break;
            }
        }
        if (arrayList.isEmpty()) {
            StringBuilder sb = new StringBuilder("自检通过：武器 ");
            if (i == 0) {
                sb.append("未启用任何选项");
            } else {
                sb.append(i2);
                sb.append(" 把 / ");
                sb.append(i);
                sb.append(" 类，概率和=1");
            }
            sb.append("；干员 ");
            if (i8 == 0) {
                sb.append("未启用任何选项");
            } else {
                sb.append(i7);
                sb.append(" 位 / ");
                sb.append(i8);
                sb.append(" 类，概率和=1");
            }
            sb.append("。名称无重复，权重范围合法。");
            return sb.toString();
        }
        StringBuilder sb2 = new StringBuilder("自检发现 " + arrayList.size() + " 项问题：");
        for (int i16 = 0; i16 < arrayList.size(); i16++) {
            if (i16 > 0) {
                sb2.append("；");
            }
            sb2.append((String) arrayList.get(i16));
        }
        return sb2.toString();
    }

    private void copyDebugReport() {
        String str;
        String str2;
        String str3;
        int i;
        int i2;
        StringBuilder sb = new StringBuilder("三角洲转盘 · 开发者模式\n版本: ");
        sb.append(this.versionName);
        sb.append(" (");
        sb.append(this.versionCode);
        sb.append(")\n包名: ");
        sb.append(getPackageName());
        sb.append("\n设备: Android ");
        sb.append(Build.VERSION.RELEASE);
        sb.append(" / API ");
        sb.append(Build.VERSION.SDK_INT);
        sb.append("\n数据: 国服 · S12 微光 · 2026-12-19\n");
        HashMap map = new HashMap();
        int i3 = 0;
        int i4 = 0;
        for (int i5 : WeaponData.ALL_CATEGORY_FILTERS) {
            Iterator<Weapon> it = WeaponData.filter(this.allWeapons, i5).iterator();
            int i6 = 0;
            while (it.hasNext()) {
                if (this.enabledWeapons.contains(it.next().name)) {
                    i6++;
                }
            }
            map.put(Integer.valueOf(i5), Integer.valueOf(i6));
            i4 += i6;
            if (i6 > 0) {
                i3++;
            }
        }
        HashMap map2 = new HashMap();
        int i7 = 0;
        int i8 = 0;
        for (int i9 : OperatorData.CATEGORY_FILTERS) {
            Iterator<Operator> it2 = OperatorData.filter(this.allOperators, i9).iterator();
            int i10 = 0;
            while (it2.hasNext()) {
                if (this.enabledOperators.contains(it2.next().name)) {
                    i10++;
                }
            }
            map2.put(Integer.valueOf(i9), Integer.valueOf(i10));
            i7 += i10;
            if (i10 > 0) {
                i8++;
            }
        }
        sb.append("\n[配置概览]\n武器: ");
        sb.append(i4);
        sb.append(" 把 / ");
        sb.append(i3);
        sb.append(" 类（启用类型等权）\n干员: ");
        sb.append(i7);
        sb.append(" 位 / ");
        sb.append(i8);
        sb.append(" 类（类型按人数加权）\n\n[武器]\n");
        int[] iArr = WeaponData.ALL_CATEGORY_FILTERS;
        int length = iArr.length;
        int i11 = 0;
        while (true) {
            String str4 = "  停用 ";
            str = "，未进入轮盘";
            str2 = ": ";
            int[] iArr2 = iArr;
            str3 = "/";
            i = i7;
            if (i11 >= length) {
                break;
            }
            int i12 = length;
            int i13 = iArr2[i11];
            int i14 = i11;
            List<Weapon> listFilter = WeaponData.filter(this.allWeapons, i13);
            int iIntValue = ((Integer) map.get(Integer.valueOf(i13))).intValue();
            HashMap map3 = map;
            float fWeightFor = 0.0f;
            for (Weapon weapon : listFilter) {
                HashMap map4 = map2;
                if (this.enabledWeapons.contains(weapon.name)) {
                    fWeightFor += weightFor(this.weaponWeights, weapon.name);
                }
                map2 = map4;
            }
            HashMap map5 = map2;
            sb.append(WeaponData.filterName(i13));
            sb.append(": ");
            sb.append(iIntValue);
            sb.append("/");
            sb.append(listFilter.size());
            if (iIntValue > 0) {
                sb.append("，类型概率 1/");
                sb.append(i3);
                sb.append("，启用权重和 ");
                sb.append(weightText(fWeightFor));
            } else {
                sb.append("，未进入轮盘");
            }
            sb.append("\n");
            for (Weapon weapon2 : listFilter) {
                if (this.enabledWeapons.contains(weapon2.name)) {
                    float fWeightFor2 = weightFor(this.weaponWeights, weapon2.name);
                    double d = (i3 <= 0 || fWeightFor <= 0.0f) ? 0.0d : (1.0d / ((double) i3)) * ((double) (fWeightFor2 / fWeightFor));
                    sb.append("  启用 ");
                    sb.append(weapon2.name);
                    sb.append("，权重 ");
                    sb.append(weightText(fWeightFor2));
                    sb.append(" = ");
                    sb.append(percent(d));
                    sb.append("\n");
                }
            }
            for (Weapon weapon3 : listFilter) {
                String str5 = str4;
                if (!this.enabledWeapons.contains(weapon3.name)) {
                    sb.append(str5);
                    sb.append(weapon3.name);
                    sb.append("\n");
                }
                str4 = str5;
            }
            iArr = iArr2;
            length = i12;
            i11 = i14 + 1;
            map = map3;
            map2 = map5;
            i7 = i;
        }
        HashMap map6 = map2;
        sb.append("\n[干员]\n");
        int[] iArr3 = OperatorData.CATEGORY_FILTERS;
        int length2 = iArr3.length;
        int i15 = 0;
        while (i15 < length2) {
            int i16 = iArr3[i15];
            int[] iArr4 = iArr3;
            int iIntValue2 = ((Integer) map6.get(Integer.valueOf(i16))).intValue();
            List<Operator> listFilter2 = OperatorData.filter(this.allOperators, i16);
            float fWeightFor3 = 0.0f;
            for (Operator operator : listFilter2) {
                int i17 = length2;
                int i18 = i15;
                int i19 = i16;
                if (this.enabledOperators.contains(operator.name)) {
                    fWeightFor3 += weightFor(this.operatorWeights, operator.name);
                }
                i15 = i18;
                length2 = i17;
                i16 = i19;
            }
            int i20 = length2;
            int i21 = i15;
            sb.append(OperatorData.filterName(i16));
            sb.append(str2);
            sb.append(iIntValue2);
            sb.append(str3);
            sb.append(listFilter2.size());
            if (iIntValue2 > 0) {
                sb.append("，类型概率 ");
                sb.append(iIntValue2);
                sb.append(str3);
                i2 = i;
                sb.append(i2);
                sb.append("，启用权重和 ");
                sb.append(weightText(fWeightFor3));
            } else {
                i2 = i;
                sb.append(str);
            }
            sb.append("\n");
            for (Operator operator2 : listFilter2) {
                float f = fWeightFor3;
                String str6 = str3;
                if (this.enabledOperators.contains(operator2.name)) {
                    float fWeightFor4 = weightFor(this.operatorWeights, operator2.name);
                    double d2 = (i2 <= 0 || f <= 0.0f) ? 0.0d : (((double) iIntValue2) / ((double) i2)) * ((double) (fWeightFor4 / f));
                    sb.append("  启用 ");
                    sb.append(operator2.name);
                    sb.append("，权重 ");
                    sb.append(weightText(fWeightFor4));
                    sb.append(" = ");
                    sb.append(percent(d2));
                    sb.append("\n");
                } else {
                    i2 = i2;
                    iIntValue2 = iIntValue2;
                    str = str;
                    str2 = str2;
                }
                fWeightFor3 = f;
                str3 = str6;
                str = str;
                iIntValue2 = iIntValue2;
                i2 = i2;
                str2 = str2;
            }
            i = i2;
            String str7 = str3;
            String str8 = str;
            String str9 = str2;
            for (Operator operator3 : listFilter2) {
                if (!this.enabledOperators.contains(operator3.name)) {
                    sb.append("  停用 ");
                    sb.append(operator3.name);
                    sb.append("\n");
                }
            }
            iArr3 = iArr4;
            str3 = str7;
            i15 = i21 + 1;
            length2 = i20;
            str = str8;
            str2 = str9;
        }
        sb.append("\n[规则]\n武器类型等权；类型内按权重 w/Σw；单把总概率 (1/K)×(w/Σw)。\n干员类型按当前启用人数加权；类型内按权重 w/Σw；每位总概率 (n/N)×(w/Σw)。\n");
        ClipboardManager clipboardManager = (ClipboardManager) getSystemService("clipboard");
        if (clipboardManager != null) {
            clipboardManager.setPrimaryClip(ClipData.newPlainText("delta-wheel-developer-report", sb.toString()));
            Toast.makeText(this, "调试报告已复制", 0).show();
        } else {
            Toast.makeText(this, "剪贴板不可用", 0).show();
        }
    }

    private void addInfoRow(LinearLayout linearLayout, String str, String str2) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.addView(text(str, 11.0f, Palette.TEXT_DIM, 0), new LinearLayout.LayoutParams(dp(76.0f), -2));
        TextView textViewText = text(str2, 11.5f, Palette.TEXT, 0);
        textViewText.setLineSpacing(dp(2.0f), 1.0f);
        linearLayout2.addView(textViewText, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(7.0f);
        linearLayout.addView(linearLayout2, layoutParams);
    }

    private void addCardTitle(LinearLayout linearLayout, String str, String str2) {
        linearLayout.addView(text(str, 17.0f, Palette.TEXT, 1));
        TextView textViewText = text(str2, 11.0f, Palette.TEXT_DIM, 0);
        textViewText.setLineSpacing(dp(2.0f), 1.0f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(4.0f);
        linearLayout.addView(textViewText, layoutParams);
    }

    private void addRootSection(LinearLayout linearLayout, String str) {
        TextView textViewText = text(str, 11.5f, Palette.ACCENT, 1);
        textViewText.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.topMargin = dp(20.0f);
        linearLayout.addView(textViewText, layoutParams);
    }

    private LinearLayout newCard() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(14.0f), dp(14.0f), dp(14.0f), dp(16.0f));
        GradientDrawable gradientDrawableRounded = rounded(Palette.SURFACE, 18.0f);
        gradientDrawableRounded.setStroke(Math.max(1, dp(1.0f)), Palette.OUTLINE);
        linearLayout.setBackground(gradientDrawableRounded);
        return linearLayout;
    }

    private void addCardToRoot(LinearLayout linearLayout, LinearLayout linearLayout2) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(12.0f);
        linearLayout.addView(linearLayout2, layoutParams);
    }

    private void readPackageInfo() {
        try {
            PackageInfo packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            this.versionName = packageInfo.versionName == null ? "?" : packageInfo.versionName;
            if (Build.VERSION.SDK_INT >= 28) {
                this.versionCode = packageInfo.getLongVersionCode();
            } else {
                this.versionCode = packageInfo.versionCode;
            }
            ApplicationInfo applicationInfo = packageInfo.applicationInfo;
            if (applicationInfo != null) {
                this.minSdk = applicationInfo.minSdkVersion;
                this.targetSdk = applicationInfo.targetSdkVersion;
            }
        } catch (PackageManager.NameNotFoundException unused) {
        }
    }

    private TextView text(String str, float f, int i, int i2) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, f);
        textView.setTextColor(i);
        textView.setTypeface(Typeface.create("sans-serif", i2));
        textView.setIncludeFontPadding(false);
        return textView;
    }

    private GradientDrawable rounded(int i, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setCornerRadius(dp(f));
        gradientDrawable.setColor(i);
        return gradientDrawable;
    }

    private GradientDrawable dot(int i) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(i);
        return gradientDrawable;
    }

    private static int withAlpha(int i, int i2) {
        return Color.argb(i2, Color.red(i), Color.green(i), Color.blue(i));
    }

    private int dp(float f) {
        return Math.round(f * this.density);
    }
}
