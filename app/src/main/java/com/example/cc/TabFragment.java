package com.example.cc;

import android.app.Activity;
import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

/**
 * A page shown in MainPage above the shared bottom nav bar. Tabs are kept alive and only hidden
 * when another tab is shown, so onShown/onHidden stand in for an activity's onResume/onPause.
 */
public abstract class TabFragment extends Fragment {

    private Activity attached;

    protected TabFragment(int layoutId) {
        super(layoutId);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        attached = requireActivity();
    }

    /** The activity this tab lives in. Still usable in network callbacks that land after a detach. */
    protected Activity host() {
        Activity current = getActivity();
        return current != null ? current : attached;
    }

    @SuppressWarnings("unchecked")
    protected <T extends View> T findViewById(int id) {
        View root = getView();
        return root == null ? null : (T) root.findViewById(id);
    }

    /** The tab became visible: the app came back to it, or the user switched to it. */
    protected void onShown() {
    }

    /** The tab stopped being visible. */
    protected void onHidden() {
    }

    /** Asked to reload while already visible, for example after paying for an order. */
    void refresh() {
        if (isResumed() && !isHidden()) {
            onShown();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isHidden()) {
            onShown();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (!isHidden()) {
            onHidden();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!isResumed()) {
            return;
        }
        if (hidden) {
            onHidden();
        } else {
            onShown();
        }
    }
}
