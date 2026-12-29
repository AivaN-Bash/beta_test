package util;

public final class SpringValue {
    public static volatile boolean reducedMotion = false;

    private float value;
    private float target;
    private float velocity;
    private final float stiffness;
    private final float damping;
    private final float mass;

    public SpringValue(float initial) {
        this(initial, 400f, 32f, 0.8f);
    }

    public SpringValue(float initial, float stiffness, float damping, float mass) {
        this.value = initial;
        this.target = initial;
        this.stiffness = stiffness;
        this.damping = damping;
        this.mass = mass;
    }

    public void setTarget(float target) {
        this.target = target;
        if (reducedMotion) {
            this.value = target;
            this.velocity = 0f;
        }
    }

    public void snap(float v) {
        this.value = v;
        this.target = v;
        this.velocity = 0f;
    }

    public void update(float dt) {
        if (reducedMotion) {
            value = target;
            velocity = 0f;
            return;
        }
        float clampedDt = Math.min(dt, 0.033f);
        float force = -stiffness * (value - target);
        float damper = -damping * velocity;
        float accel = (force + damper) / mass;
        velocity += accel * clampedDt;
        value += velocity * clampedDt;
        if (Math.abs(target - value) < 0.001f && Math.abs(velocity) < 0.005f) {
            value = target;
            velocity = 0f;
        }
    }

    public float get() {
        return value;
    }

    public float getTarget() {
        return target;
    }
}
