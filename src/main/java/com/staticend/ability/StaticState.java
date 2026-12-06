package com.staticend.ability;

/** Per-entity state for the gear abilities. Added to every entity by a mixin; not saved. */
public interface StaticState {
	/** Game time until which this entity cannot teleport (Jammed). */
	long staticend$jammedUntil();

	void staticend$setJammedUntil(long gameTime);

	/** Levitated in the End wearing Static Boots, and has not landed since (Steady Signal). */
	boolean staticend$steadyLanding();

	void staticend$setSteadyLanding(boolean value);

	/** Being carried out of the void by the full set (Ghost Signal). */
	boolean staticend$ghostRescue();

	void staticend$setGhostRescue(boolean value);

	static StaticState of(Object entity) {
		return (StaticState) entity;
	}
}
