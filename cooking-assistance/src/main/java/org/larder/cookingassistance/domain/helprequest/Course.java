package org.larder.cookingassistance.domain.helprequest;

/**
 * One course of a proposed Menu, at its step in the serving order (courses served in parallel share
 * a step), with the dish and its recipe (INV-32).
 */
public record Course(int step, String dish, RecipeId recipe) {}
