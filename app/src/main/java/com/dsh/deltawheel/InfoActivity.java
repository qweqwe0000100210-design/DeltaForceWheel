package com.dsh.deltawheel;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
public final class InfoActivity extends Activity {
    static final String EXTRA_PAGE = "page";
    static final String PAGE_CHANGELOG = "changelog";
    static final String PAGE_TUTORIAL = "tutorial";
    private boolean changelog;
    private float density;
    private String versionName = "?";

    static void open(Activity activity, String str) {
        activity.startActivity(new Intent(activity, (Class<?>) InfoActivity.class).putExtra(EXTRA_PAGE, str));
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.density = getResources().getDisplayMetrics().density;
        readVersion();
        this.changelog = PAGE_CHANGELOG.equals(getIntent().getStringExtra(EXTRA_PAGE));
        Window window = getWindow();
        window.addFlags(Integer.MIN_VALUE);
        window.setStatusBarColor(Palette.BG);
        window.setNavigationBarColor(Palette.BG);
        window.getDecorView().setSystemUiVisibility(0);
        setContentView(buildContent());
    }

    private void readVersion() {
        try {
            PackageInfo packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            this.versionName = packageInfo.versionName == null ? "?" : packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException unused) {
        }
    }

    private View buildContent() {
        String str;
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(2);
        scrollView.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{-15919341, Palette.BG}));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(16.0f), dp(12.0f), dp(16.0f), dp(28.0f));
        scrollView.addView(linearLayout, new FrameLayout.LayoutParams(-1, -2));
        TextView textViewText = text("‹ 返回主界面", 13.0f, Palette.ACCENT, 1);
        textViewText.setGravity(16);
        textViewText.setPadding(0, dp(6.0f), dp(8.0f), dp(6.0f));
        textViewText.setClickable(true);
        textViewText.setFocusable(true);
        textViewText.setMinHeight(dp(40.0f));
        textViewText.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                InfoActivity.this.onBackClick(view);
            }
        });
        linearLayout.addView(textViewText, new LinearLayout.LayoutParams(-2, -2));
        View view = new View(this);
        view.setBackground(rounded(Palette.ACCENT, 2.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(28.0f), dp(3.0f));
        layoutParams.topMargin = dp(8.0f);
        linearLayout.addView(view, layoutParams);
        TextView textViewText2 = text(this.changelog ? "RELEASE NOTES / 更新记录" : "FIELD GUIDE / 使用说明", 10.0f, Palette.ACCENT, 1);
        textViewText2.setLetterSpacing(0.1f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.topMargin = dp(9.0f);
        linearLayout.addView(textViewText2, layoutParams2);
        TextView textViewText3 = text(this.changelog ? "更新日志" : "使用教程", 30.0f, Palette.TEXT, 1);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams3.topMargin = dp(4.0f);
        linearLayout.addView(textViewText3, layoutParams3);
        boolean z = this.changelog;
        String str2 = this.versionName;
        if (z) {
            str = "三角洲转盘 · v" + str2 + " · 从 v1.0 到当前版本";
        } else {
            str = "三角洲转盘 · v" + str2 + " · 轮盘、权重与开发者模式";
        }
        TextView textViewText4 = text(str, 11.5f, Palette.TEXT_DIM, 0);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams4.topMargin = dp(7.0f);
        linearLayout.addView(textViewText4, layoutParams4);
        if (this.changelog) {
            addChangelog(linearLayout);
        } else {
            addTutorial(linearLayout);
        }
        TextView textViewText5 = text("国服 S12「微光」 · 数据截至 2026.12", 10.5f, Palette.TEXT_FAINT, 0);
        textViewText5.setGravity(1);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams5.topMargin = dp(18.0f);
        linearLayout.addView(textViewText5, layoutParams5);
        return scrollView;
    }
    void onBackClick(View view) {
        finish();
    }

    private void addTutorial(LinearLayout linearLayout) {
        addGuideCard(linearLayout, "开始使用", new String[]{"主界面底部有「使用教程」和「更新日志」两个按钮，可打开本页和版本记录。", "页面同时显示武器转盘和干员转盘，两个转盘互不影响。", "每个转盘分两步：第一步抽类型，第二步在该类型内抽具体武器或干员。", "点「抽取类型」或直接点转盘旋转；类型抽出后，按钮变为「抽取枪械」或「抽取干员」，再点即可抽具体目标。", "结果卡会显示抽中的类型或目标、类型概率、权重、类型内概率与总概率。"});
        addGuideCard(linearLayout, "抽类型后有哪些选项", new String[]{"「重抽类型」：回到类型轮盘并立即重新抽取类型。", "「返回初始转盘」：回到类型轮盘，但不自动抽取；需要再点「抽取类型」。", "旋转过程中会出现「取消抽取」：类型阶段取消回到起点；具体目标阶段取消会保留已抽出的类型。", "抽中最终目标后，按钮变为「再抽一次」，从类型阶段重新开始。", "每个转盘各自保留本次打开 App 期间的最近 12 条抽中记录，可左右滑动查看。"});
        addGuideCard(linearLayout, "概率与权重", new String[]{"默认所有选项权重为 1.0。", "武器：若启用 K 个类型，每个类型概率为 1/K；类型内按权重 w/Σw；单把总概率为 (1/K)×(w/Σw)。", "干员：若启用 N 位、某类型启用 n 位，则该类型概率为 n/N；类型内按权重 w/Σw；每位总概率为 (n/N)×(w/Σw)。", "默认权重全为 1.0 时，武器类型等概率、类型内等概率；每位干员仍为 1/N。", "权重改变的是具体目标轮盘中的扇区面积和类型内条件概率；第一阶段的类型轮盘概率规则不变。"});
        addGuideCard(linearLayout, "开发者模式", new String[]{"在主界面空白处连续点击 10 次进入；两次点击间隔超过 2 秒、点击控件、滑动页面或切到后台都会清空计数。", "列出游戏内全部 69 把武器和 18 位干员，可勾选加入转盘或取消勾选移除；每个类型标题右侧可「全选 / 清空」。", "勾选后该条目的「权重」按钮才可用；点击后在 1.0 - 10.0 之间调整，步长 0.1。未勾选时按钮禁用。", "「全部启用」保留现有权重；「恢复默认」恢复 41 把启用武器、18 位干员，并把权重全部重置为 1.0。", "「运行数据自检」检查配置、重复名称、权重范围和概率和；「复制调试报告」导出当前完整配置。", "页面底部「返回主界面」退出；所有改动会保存，返回后两个转盘按新配置重建。"});
        addGuideCard(linearLayout, "调试码", new String[]{"点击「生成调试码」会把当前启用项和权重编码为 DFW1-... 并复制到剪贴板，同时显示在输入框中。", "在另一台设备的开发者模式中粘贴调试码，点击「导入调试码」即可直接使用；需要相同数据版本的 App。", "调试码带有版本号和校验，损坏、格式错误或数据版本不匹配时会拒绝导入。"});
        addGuideCard(linearLayout, "数据与安装", new String[]{"数据口径：国服 S12「微光」，数据截至 2026-12-19。", "当前包含全部 69 把武器和 18 位干员；默认启用 41 把武器、18 位干员。", "已删除国际服别名 CI-19，保留国服名称「腾龙」。", "应用无需联网、无广告，不申请存储或网络权限；配置仅保存在本机。", "新版本沿用同一签名，可直接覆盖安装。"});
    }

    private void addChangelog(LinearLayout linearLayout) {
        LinearLayout linearLayoutNewCard = newCard(false);
        TextView textViewText = text("以下按版本倒序记录每次发布的功能变化。早期版本中的枪械数量为当时的数据，之后版本可能调整。", 12.0f, Palette.TEXT_DIM, 0);
        textViewText.setLineSpacing(dp(3.0f), 1.0f);
        linearLayoutNewCard.addView(textViewText);
        addCardToRoot(linearLayout, linearLayoutNewCard);
        addVersionCard(linearLayout, "v2.4", "2026-12-20", true, new String[]{"主界面底部新增「使用教程」和「更新日志」两个按钮，分别进入独立页面。", "新增使用教程页和完整版本更新日志（本页）。", "其它转盘、权重和开发者模式功能未改动。"});
        addVersionCard(linearLayout, "v2.3", "2026-12-20", false, new String[]{"开发者模式每个条目新增「权重」按钮；未勾选时不可调整，勾选后可调 1.0 - 10.0，步长 0.1。", "权重决定具体目标轮盘扇区面积和类型内条件概率；第一阶段类型概率规则不变。", "概率百分比、数据自检和调试报告改为加权计算。", "新增 DFW1-... 调试码，可生成并复制，在另一台设备导入启用项和权重；含版本与校验。", "「全部启用」保留权重；「恢复默认」同时把权重重置为 1.0。"});
        addVersionCard(linearLayout, "v2.2", "2026-12-20", false, new String[]{"两个转盘在第一步抽出类型后新增「返回初始转盘」选项。", "点击后回到类型轮盘但不自动旋转；原有「重抽类型」仍立即重抽。"});
        addVersionCard(linearLayout, "v2.1", "2026-12-20", false, new String[]{"删除开发者页面顶部的「返回」和 INTERNAL 标识。", "开发者页面只保留底部的「返回主界面」按钮。"});
        addVersionCard(linearLayout, "v2.0", "2026-12-20", false, new String[]{"开发者模式可编辑游戏内全部 69 把武器和 18 位干员；支持逐项勾选及类型全选 / 清空。", "实时显示总概率和类型概率，配置自动保存，返回主界面后重建转盘。", "新增全部启用、恢复默认、数据自检；没有启用项时对应转盘显示空转盘。"});
        addVersionCard(linearLayout, "v1.9", "2026-12-20", false, new String[]{"删除重复的国际服别名 CI-19，保留国服名称「腾龙」。", "突击步枪从 22 把变为 21 把，启用武器从 42 把变为 41 把。", "后续数据只以国服为准，开发者报告同步更新。"});
        addVersionCard(linearLayout, "v1.8", "2026-12-20", false, new String[]{"新增隐藏开发者模式：主界面空白处连续点击 10 次进入；点击间隔过长、操作控件、滚动或切后台会重置计数。", "开发者页显示全部类型和选项、版本设备信息、概率规则等，并提供数据自检和复制调试报告。", "当时开发者模式仅用于查看，不支持修改配置。"});
        addVersionCard(linearLayout, "v1.7", "2026-12-19", false, new String[]{"所有类型、武器和干员文字沿转盘外缘排列并居中。", "长名称自动缩放，文字方向随所在位置翻转以保持可读。"});
        addVersionCard(linearLayout, "v1.6", "2026-12-19", false, new String[]{"武器类型轮盘改为 4 个类型等概率，每个类型 1/4。", "类型内每把枪等概率；结果卡同时显示类型内概率与总概率。", "干员类型仍按人数加权。"});
        addVersionCard(linearLayout, "v1.5", "2026-12-19", false, new String[]{"仅移除狙击步枪和射手步枪两个类型。", "启用武器从 57 把变为 42 把，其它功能不变。"});
        addVersionCard(linearLayout, "v1.4", "2026-12-19", false, new String[]{"两个转盘各增加「取消抽取」，仅在旋转时显示。", "取消类型阶段回到起点；取消具体目标阶段保留已抽出的类型。", "取消不会产生结果，也不会写入抽取记录。"});
        addVersionCard(linearLayout, "v1.3", "2026-12-19", false, new String[]{"取消手动选类型，两个转盘都改为两阶段随机抽取：先抽类型，再抽具体目标。", "新增「重抽类型」和「再抽一次」。", "当时类型轮盘按类型数量加权，单把枪总概率为 1/57。"});
        addVersionCard(linearLayout, "v1.2", "2026-12-19", false, new String[]{"枪械和干员转盘同时显示，二者完全独立。", "取消原来的全部随机抽取，改为先手动选类型，再在类型内抽具体目标。", "武器 6 个类型、干员 4 个类型；按钮、结果卡和记录互不影响。"});
        addVersionCard(linearLayout, "v1.1", "2026-12-19", false, new String[]{"新增 18 位干员转盘，顶部增加枪械 / 干员切换。", "每位干员概率为 1/18；支持按干员类型筛选，各自保留抽中记录。"});
        addVersionCard(linearLayout, "v1.0", "2026-12-19", false, new String[]{"首个版本：单个随机转盘，收录当时 57 把枪，每把概率 1/57。", "支持按步枪 / 机枪 / 冲锋枪筛选；显示抽中结果和最近记录。", "无需联网，不申请存储或网络权限。"});
    }

    private void addGuideCard(LinearLayout linearLayout, String str, String[] strArr) {
        LinearLayout linearLayoutNewCard = newCard(false);
        linearLayoutNewCard.addView(text(str, 16.0f, Palette.TEXT, 1));
        for (String str2 : strArr) {
            addBullet(linearLayoutNewCard, str2);
        }
        addCardToRoot(linearLayout, linearLayoutNewCard);
    }

    private void addVersionCard(LinearLayout linearLayout, String str, String str2, boolean z, String[] strArr) {
        LinearLayout linearLayoutNewCard = newCard(z);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.addView(text(str, 19.0f, z ? Palette.ACCENT : Palette.TEXT, 1));
        if (z) {
            TextView textViewText = text("当前版本", 9.5f, Palette.ACCENT_INK, 1);
            textViewText.setPadding(dp(7.0f), dp(3.0f), dp(7.0f), dp(3.0f));
            textViewText.setBackground(rounded(Palette.ACCENT, 7.0f));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.leftMargin = dp(8.0f);
            linearLayout2.addView(textViewText, layoutParams);
        }
        linearLayout2.addView(new View(this), new LinearLayout.LayoutParams(0, dp(1.0f), 1.0f));
        linearLayout2.addView(text(str2, 10.5f, Palette.TEXT_DIM, 0));
        linearLayoutNewCard.addView(linearLayout2);
        for (String str3 : strArr) {
            addBullet(linearLayoutNewCard, str3);
        }
        addCardToRoot(linearLayout, linearLayoutNewCard);
    }

    private void addBullet(LinearLayout linearLayout, String str) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(48);
        linearLayout2.addView(text("•", 14.0f, Palette.ACCENT, 1), new LinearLayout.LayoutParams(dp(15.0f), -2));
        TextView textViewText = text(str, 12.2f, Palette.TEXT_DIM, 0);
        textViewText.setLineSpacing(dp(3.0f), 1.0f);
        linearLayout2.addView(textViewText, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(7.0f);
        linearLayout.addView(linearLayout2, layoutParams);
    }

    private LinearLayout newCard(boolean z) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(14.0f), dp(14.0f), dp(14.0f), dp(16.0f));
        GradientDrawable gradientDrawableRounded = rounded(Palette.SURFACE, 18.0f);
        gradientDrawableRounded.setStroke(Math.max(1, dp(1.0f)), z ? withAlpha(Palette.ACCENT, 155) : Palette.OUTLINE);
        linearLayout.setBackground(gradientDrawableRounded);
        return linearLayout;
    }

    private void addCardToRoot(LinearLayout linearLayout, LinearLayout linearLayout2) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(12.0f);
        linearLayout.addView(linearLayout2, layoutParams);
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

    private static int withAlpha(int i, int i2) {
        return Color.argb(i2, Color.red(i), Color.green(i), Color.blue(i));
    }

    private int dp(float f) {
        return Math.round(f * this.density);
    }
}
