
import DeliveryBadge from "./DeliveryBadge";


export default function RecentDeliveries({

    deliveries = []

}) {

    const recent = [...deliveries]

        .sort((a, b) => a.ballNumber - b.ballNumber)

        .slice(-6);

    return (

        <section className="panel recent-deliveries">

            <div className="panel-heading">

                <h3>Recent Deliveries</h3>

                <span className="muted-text">
                    Last {recent.length} balls
                </span>

            </div>

            {recent.length === 0 ? (

                <div className="empty-state">

                    No deliveries yet.

                </div>

            ) : (

                <div className="recent-delivery-list">

                    {recent.map(delivery => (

                        <div

                            className="recent-delivery-item"

                            key={delivery.ballNumber}

                        >

                            <DeliveryBadge
                                delivery={delivery}
                                size={38}
                            />

                            <small>
                                {delivery.overNumber}
                            </small>

                        </div>

                    ))}

                </div>

            )}

        </section>
    );
}
