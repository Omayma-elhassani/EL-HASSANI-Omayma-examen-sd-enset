package ma.enset.common.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public abstract class BaseCommand<T> {
    @TargetAggregateIdentifier
    private T id;
}
