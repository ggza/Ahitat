package gz.rmbgysz.ahitat.internal

import android.widget.TextView
import androidx.core.view.ViewCompat

interface HasOnViewAttachListener {
    fun setOnViewAttachListener(listener: OnViewAttachListener?)

    interface OnViewAttachListener {
        fun onAttach()

        fun onDetach()
    }

    /**
     * Helper class to implement [HasOnViewAttachListener].
     * Usual implementation should look like this:
     * <pre>
     * `class MyClass extends TextView implements HasOnViewAttachListener {
     *
     * private HasOnViewAttachListenerDelegate delegate
     *
     *
     * public void setOnViewAttachListener(OnViewAttachListener listener) {
     * if (delegate == null) delegate = new HasOnViewAttachListenerDelegate(this);
     * delegate.setOnViewAttachListener(listener);
     * }
     *
     *
     * protected void onAttachedToWindow() {
     * super.onAttachedToWindow();
     * delegate.onAttachedToWindow();
     * }
     *
     *
     * protected void onDetachedFromWindow() {
     * super.onDetachedFromWindow();
     * delegate.onDetachedFromWindow();
     * }
     *
     * }
    ` *
    </pre> *
     */
    @Suppress("DEPRECATION")
    class HasOnViewAttachListenerDelegate(private val view: TextView) {
        private var listener: OnViewAttachListener? = null

        fun setOnViewAttachListener(listener: OnViewAttachListener?) {
            if (this.listener != null) this.listener!!.onDetach()
            this.listener = listener
            if (ViewCompat.isAttachedToWindow(view) && listener != null) {
                listener.onAttach()
            }
        }

        fun onAttachedToWindow() {
            if (listener != null) listener!!.onAttach()
        }

        fun onDetachedFromWindow() {
            if (listener != null) listener!!.onDetach()
        }
    }
}