package com.staticend.ability;

/** A projectile Glitch Dodge can make fizzle out (shulker bullets). Added by a mixin. */
public interface Fizzles {
	/** Removes the projectile at the end of its tick. */
	void staticend$fizzle();
}
