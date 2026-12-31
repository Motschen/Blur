package eu.midnightdust.blur.animations;

public class AnimationState {
    /// number in range [0, 1], denotes how much the animation has advanced from start to finish
    public float time;
    /// the starting position of the animation
    public float startValue;
    /// the current position of the animation
    public float value;
    /// the ending position of the animation
    public float targetValue;

    public AnimationState(float timeState, float startValue, float currentValue, float targetValue) {
        this.time = timeState;
        this.startValue = startValue;
        this.value = currentValue;
        this.targetValue = targetValue;
    }
}
