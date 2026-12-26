
import { useState } from "react";

import {

    ResponsiveContainer,

    LineChart,

    Line,

    XAxis,

    YAxis,

    CartesianGrid,

    Tooltip,

    Legend,

    ReferenceLine

} from "recharts";

import { ChartNoAxesCombined } from "lucide-react";


function ProbabilityTooltip({ active, payload }) {

    if (!active || !payload?.length) {
        return null;
    }

    const delivery = payload[0].payload;

    return (

        <div className="probability-tooltip">

            <strong>

                Innings {delivery.inningsNumber}

                {" · Over "}

                {delivery.overNumber}

            </strong>

            <p>

                Score: {delivery.runs}/{delivery.wickets}

            </p>

            <p>

                {delivery.bowlerName}

                {" to "}

                {delivery.batterName}

            </p>

            <p>Outcome: {delivery.outcome}</p>

            {payload.map(item => (

                <div

                    key={item.dataKey}

                    style={{ color: item.color }}

                >

                    {item.name}: {Number(item.value).toFixed(1)}%

                </div>

            ))}

        </div>
    );
}


export default function WinProbabilityChart({

    history

}) {

    const [inningsFilter, setInningsFilter] =
        useState("ALL");


    const allDeliveries = [...(history?.history || [])]

        .sort((a, b) => a.ballNumber - b.ballNumber);


    const deliveries = allDeliveries.filter(

        delivery =>

            inningsFilter === "ALL" ||

            delivery.inningsNumber === Number(inningsFilter)

    );


    const secondInningsStart = allDeliveries.find(

        delivery => delivery.inningsNumber === 2

    );


    return (

        <section className="panel probability-chart-panel">

            <div className="panel-heading">

                <h3>

                    <ChartNoAxesCombined size={21} />

                    Win Probability Timeline

                </h3>

                <span className="muted-text">

                    {deliveries.length} deliveries

                </span>

            </div>

            <div className="filter-buttons">

                {[
                    ["ALL", "Full Match"],
                    ["1", "1st Innings"],
                    ["2", "2nd Innings"]

                ].map(([value, label]) => (

                    <button

                        key={value}

                        className={
                            `filter-button ${
                                inningsFilter === value ? "active" : ""
                            }`
                        }

                        aria-pressed={inningsFilter === value}

                        onClick={() => setInningsFilter(value)}

                    >

                        {label}

                    </button>

                ))}

            </div>

            {deliveries.length === 0 ? (

                <div className="empty-state">

                    Probability history will appear

                    once deliveries are recorded.

                </div>

            ) : (

                <div className="probability-chart-container">

                    <ResponsiveContainer

                        width="100%"

                        height={340}

                    >

                        <LineChart

                            data={deliveries}

                            margin={{

                                top: 20,

                                right: 15,

                                left: 0,

                                bottom: 15

                            }}

                        >

                            <CartesianGrid

                                stroke="#29384D"

                                strokeDasharray="4 4"

                                vertical={false}

                            />

                            <XAxis

                                dataKey="ballNumber"

                                type="number"

                                domain={["dataMin", "dataMax"]}

                                stroke="#94A3B8"

                                tick={{ fontSize: 11 }}

                                label={{

                                    value: "Match Deliveries",

                                    position: "insideBottom",

                                    offset: -10,

                                    fill: "#94A3B8"

                                }}

                            />

                            <YAxis

                                domain={[0, 100]}

                                ticks={[0, 25, 50, 75, 100]}

                                tickFormatter={value => `${value}%`}

                                stroke="#94A3B8"

                                tick={{ fontSize: 11 }}

                                width={48}

                            />

                            <Tooltip

                                content={<ProbabilityTooltip />}

                            />

                            <Legend

                                verticalAlign="top"

                                height={35}

                            />

                            <ReferenceLine

                                y={50}

                                stroke="#64748B"

                                strokeDasharray="5 5"

                            />

                            {inningsFilter === "ALL" &&

                                secondInningsStart && (

                                <ReferenceLine

                                    x={secondInningsStart.ballNumber}

                                    stroke="#94A3B8"

                                    strokeDasharray="5 5"

                                    label={{

                                        value: "2nd Innings",

                                        fill: "#CBD5E1",

                                        fontSize: 11,

                                        position: "insideTopRight"

                                    }}

                                />

                            )}

                            <Line

                                type="linear"

                                dataKey="team1WinProbability"

                                name={history?.team1 || "India"}

                                stroke="#3975C6"

                                strokeWidth={3}

                                dot={false}

                                activeDot={{ r: 5 }}

                                isAnimationActive={false}

                            />

                            <Line

                                type="linear"

                                dataKey="team2WinProbability"

                                name={history?.team2 || "Australia"}

                                stroke="#D4AD46"

                                strokeWidth={3}

                                dot={false}

                                activeDot={{ r: 5 }}

                                isAnimationActive={false}

                            />

                        </LineChart>

                    </ResponsiveContainer>

                </div>

            )}

            <div className="table-note">

                Each point represents the estimated winning

                chances after a recorded delivery.

            </div>

        </section>
    );
}
