package com.example.cc;

import android.app.Activity;
import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

/**
 * Base class for the buyer tabs. Tabs stay alive and are only hidden,
 * so onShown and onHidden are used instead of onResume and onPause.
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

    protected Activity host() {
        Activity current = getActivity();
        return current != null ? current : attached;
    }

    @SuppressWarnings("unchecked")
    protected <T extends View> T findViewById(int id) {
        View root = getView();
        return root == null ? null : (T) root.findViewById(id);
    }

    protected void onShown() {
    }

    protected void onHidden() {
    }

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
