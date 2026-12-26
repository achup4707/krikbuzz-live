
export default function DeliveryBadge({

    delivery,
    size = 34

}) {

    if (!delivery) {
        return null;
    }

    const wicket =
        delivery.wicket || delivery.outcome === "WICKET";

    const runs = Number(
        delivery.runs ?? delivery.ballRuns ?? 0
    );

    const label = wicket
        ? "W"
        : runs === 0
            ? "•"
            : String(runs);

    const type = wicket

        ? "wicket"

        : runs === 6

            ? "six"

            : runs === 4

                ? "four"

                : runs === 0

                    ? "dot"

                    : "normal";

    return (

        <span

            className={`delivery-badge ${type}`}

            style={{
                width: size,
                height: size
            }}

            title={
                wicket
                    ? "Wicket"
                    : `${runs} run${runs === 1 ? "" : "s"}`
            }

        >

            {label}

        </span>
    );
}
