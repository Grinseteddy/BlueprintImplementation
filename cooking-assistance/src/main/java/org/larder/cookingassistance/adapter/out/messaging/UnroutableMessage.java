package org.larder.cookingassistance.adapter.out.messaging;

/**
 * The broker confirmed a message but returned it: no queue is bound to its channel (AsyncAPI
 * binding mandatory). Backlog #8: nobody subscribes yet, so there is nothing to deliver.
 */
public final class UnroutableMessage extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public UnroutableMessage(String channel) {
    super("no queue is bound for " + channel);
  }
}
