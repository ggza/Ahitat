package gz.rmbgysz.ahitat.widget

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatToggleButton
import gz.rmbgysz.ahitat.Iconify.compute
import gz.rmbgysz.ahitat.internal.HasOnViewAttachListener
import gz.rmbgysz.ahitat.internal.HasOnViewAttachListener.HasOnViewAttachListenerDelegate
import gz.rmbgysz.ahitat.internal.HasOnViewAttachListener.OnViewAttachListener

class IconToggleButton : AppCompatToggleButton, HasOnViewAttachListener {
    private var delegate: HasOnViewAttachListenerDelegate? = null

    constructor(context: Context, attrs: AttributeSet?, defStyle: Int) : super(
        context,
        attrs,
        defStyle
    ) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init()
    }

    constructor(context: Context) : super(context) {
        init()
    }

    private fun init() {
        transformationMethod = null
    }

    override fun setText(text: CharSequence?, type: BufferType?) {
        super.setText(compute(context, text, this), BufferType.NORMAL)
    }

    override fun setOnViewAttachListener(listener: OnViewAttachListener?) {
        if (delegate == null) delegate = HasOnViewAttachListenerDelegate(this)
        delegate!!.setOnViewAttachListener(listener)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        delegate!!.onAttachedToWindow()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        delegate!!.onDetachedFromWindow()
    }
}
