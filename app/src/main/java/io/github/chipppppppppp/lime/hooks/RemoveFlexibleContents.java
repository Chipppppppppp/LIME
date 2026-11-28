package io.github.chipppppppppp.lime.hooks;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import io.github.chipppppppppp.lime.HookEnv;

public class RemoveFlexibleContents implements IHook {
    int recommendationResId, serviceNameResId, notificationResId;
    int serviceRowContainerResId, serviceIconResId, serviceCarouselResId;
    int serviceTitleBackgroundResId, serviceTitleResId, serviceSeeMoreResId, serviceSeeMoreBadgeResId;

    @Override
    public void hook(HookEnv env) throws Throwable {
        env.hookAllMethods(
                env.findClass("jp.naver.line.android.activity.main.MainActivity"),
                "onResume",
                chain -> {
                    Context context = (Context) chain.getThisObject();

                    recommendationResId = getIdByName(context, "home_tab_contents_recommendation_placement");
                    serviceNameResId = getIdByName(context, "home_tab_service_name");
                    notificationResId = getIdByName(context, "notification_hub_row_rolling_view_group");
                    serviceRowContainerResId = getIdByName(context, "service_row_container");
                    serviceIconResId = getIdByName(context, "home_tab_service_icon");
                    serviceCarouselResId = getIdByName(context, "home_tab_service_carousel");
                    serviceTitleBackgroundResId = getIdByName(context, "home_tab_service_title_background");
                    serviceTitleResId = getIdByName(context, "home_tab_service_title");
                    serviceSeeMoreResId = getIdByName(context, "home_tab_service_see_more");
                    serviceSeeMoreBadgeResId = getIdByName(context, "home_tab_service_see_more_badge");
                    return chain.proceed();
                }
        );

        env.hookMethod(
                View.class,
                "onAttachedToWindow",
                new Class<?>[0],
                chain -> {
                    View view = (View) chain.getThisObject();

                    int viewId = view.getId();
                    if (env.options.removeRecommendation.checked && viewId == recommendationResId
                            || env.options.removeServiceLabels.checked && viewId == serviceNameResId
                            || env.options.removeAllServices.checked && (viewId == serviceRowContainerResId
                            || viewId == serviceIconResId
                            || viewId == serviceCarouselResId
                            || viewId == serviceTitleBackgroundResId
                            || viewId == serviceTitleResId
                            || viewId == serviceSeeMoreResId
                            || viewId == serviceSeeMoreBadgeResId)) {
                        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
                        layoutParams.height = 0;
                        view.setLayoutParams(layoutParams);
                        view.setVisibility(View.GONE);
                        // LINE re-shows these containers on a later layout pass; keep them
                        // collapsed so the row does not reappear.
                        view.getViewTreeObserver().addOnGlobalLayoutListener(
                                new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                                    @Override
                                    public void onGlobalLayout() {
                                        if (view.getVisibility() != View.GONE) {
                                            view.setVisibility(View.GONE);
                                        }
                                        ViewGroup.LayoutParams p2 = view.getLayoutParams();
                                        if (p2 != null && p2.height != 0) {
                                            p2.height = 0;
                                            view.setLayoutParams(p2);
                                        }
                                    }
                                });
                    } else if (viewId == notificationResId) {
                        ((View) view.getParent()).setVisibility(View.GONE);
                    }
                    return chain.proceed();
                }
        );
    }

    private int getIdByName(Context context, String resourceName) {
        return context.getResources().getIdentifier(resourceName, "id", context.getPackageName());
    }

}
