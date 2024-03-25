package de.tum.in.probmodels.generator;

import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import parser.State;
import prism.ModelGenerator;
import prism.PrismException;

public class MdpGenerator extends PrismGenerator {
  protected static final Logger logger = Logger.getLogger(MdpGenerator.class.getName());
  protected final String reachTargetState;

  public MdpGenerator(ModelGenerator generator) {
    super(generator);
    reachTargetState = "";
  }

  public MdpGenerator(ModelGenerator generator, String reachTargetState) {
    super(generator);
    this.reachTargetState = reachTargetState;
  }

  @Override
  public Collection<Choice<State>> getChoices(State state) throws PrismException {
    ModelGenerator generator = generator();
    generator.exploreState(state);

    if (!reachTargetState.isEmpty()) {
      if (generator.isLabelTrue(reachTargetState)) {
        logger.log(Level.WARNING, "Changing target state " + state + " to self loop");
        return Collections.singleton(Choice.selfLoop(state));
      }
    }

    int choiceCount = generator.getNumChoices();
    List<Choice<State>> choices = new ArrayList<>(choiceCount);

    for (int choiceIndex = 0; choiceIndex < choiceCount; choiceIndex++) {
      int transitionCount = generator.getNumTransitions(choiceIndex);
      Object actionLabel = generator.getChoiceAction(choiceIndex);

      Object2DoubleMap<State> map = new Object2DoubleOpenHashMap<>(transitionCount);
      map.defaultReturnValue(Double.NaN);
      transitions(choiceIndex, transitionCount)
          .forEach(entry -> map.mergeDouble(entry.getKey(), entry.getDoubleValue(), Double::sum));
      choices.add(Choice.of(actionLabel, map));
    }

    return choices;
  }

  @Override
  public String toString() {
    return "MDPgen";
  }
}
