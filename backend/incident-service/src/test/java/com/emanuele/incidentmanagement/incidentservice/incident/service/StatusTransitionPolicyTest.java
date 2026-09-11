package com.emanuele.incidentmanagement.incidentservice.incident.service;
import com.emanuele.incidentmanagement.incidentservice.common.exception.BusinessRuleException;
import com.emanuele.incidentmanagement.incidentservice.incident.model.IncidentStatus;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
class StatusTransitionPolicyTest {
    private final StatusTransitionPolicy policy=new StatusTransitionPolicy();
    @Test void acceptsExpectedTransition(){assertThatCode(()->policy.validate(IncidentStatus.ASSIGNED,IncidentStatus.IN_PROGRESS)).doesNotThrowAnyException();}
    @Test void rejectsClosedToInProgress(){assertThatThrownBy(()->policy.validate(IncidentStatus.CLOSED,IncidentStatus.IN_PROGRESS)).isInstanceOf(BusinessRuleException.class);}
}
