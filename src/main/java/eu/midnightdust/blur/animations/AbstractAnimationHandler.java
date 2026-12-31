package eu.midnightdust.blur.animations;

import eu.midnightdust.blur.Blur;
import eu.midnightdust.blur.config.BlurConfig;
import org.joml.Math;


public abstract class AbstractAnimationHandler<E extends Enum<E> & IEnumAnimationTarget> implements IAnimationHandler<E> {
    private final AnimationState state;
    protected E target = null;
    protected E pendingTarget = null;

    public AbstractAnimationHandler(E defaultAnimationState) {
        this.target = defaultAnimationState;
        state = new AnimationState(
                0.0F,
                defaultAnimationState.getTargetValue(),
                defaultAnimationState.getTargetValue(),
                defaultAnimationState.getTargetValue()
        );
    }

    public void stepAnimation(float deltaSeconds, BlurConfig.Easing easing) {
        float newTimeState = Math.clamp(0, 1, state.time + (1000 * deltaSeconds / getAnimationTimeMillis()));
        var newValue = Math.lerp(state.startValue, state.targetValue, easing.apply((double) newTimeState).floatValue());

        state.time = newTimeState;
        state.value = newValue;
    }

    @Override
    public int getAnimationTimeMillis() {
        if (getTarget() == null) {
            return BlurConfig.fadeTimeMillis;
        }
        return getTarget().getAnimationTimeMillis();
    }

    /// must be called only once per frame, when called it initiates pending animations (if any) and calls `stepAnimation`.
    @Override
    public void updateAnimation(float deltaSeconds, BlurConfig.Easing easing) {
        if (getAnimationTimeMillis() == 0 || deltaSeconds <= 0) return;
        if (pendingTarget != null) {
            initNewTarget(deltaSeconds, easing);
        }
        if (getTarget() == null || getTimeState() > 0.99) return;
        // actually update the animation
        stepAnimation(deltaSeconds, easing);
    }

    protected void initNewTarget(float deltaSeconds, BlurConfig.Easing easing) {
        Blur.LOGGER.info("New Animation Target: {}.{}", pendingTarget.getClass().getCanonicalName(), pendingTarget);

        target = pendingTarget;
        state.startValue = state.value;
        state.targetValue = pendingTarget.getTargetValue();
        state.time = 0.0F;
        pendingTarget = null;
    }

    @Override
    public float getCurrentValue() {
        return state.value;
    }

    @Override
    public float getTimeState() {
        return state.time;
    }

    @Override
    public E getTarget() {
        return target;
    }

    @Override
    public void setTarget(E target) {
        // same target is pending, return
        if (target == pendingTarget) return;
        // same target as our current, clear pending state
        if (target == getTarget()) {
            pendingTarget = null;
        } else {
            // new pending target
            pendingTarget = target;
        }
    }
}
