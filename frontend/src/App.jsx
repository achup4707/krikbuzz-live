
import { useState } from "react";

import { LoaderCircle, Radio } from "lucide-react";

import { useAuth } from "./context/AuthContext";

import Dashboard from "./pages/Dashboard";

import Login from "./pages/Login";

import Register from "./pages/Register";

import "./App.css";


export default function App() {

    const [page, setPage] = useState("dashboard");


    const {

        user,

        token,

        loading,

        logout

    } = useAuth();


    function navigate(nextPage) {

        setPage(

            nextPage === "login" ||

            nextPage === "register"

                ? nextPage

                : "dashboard"

        );

        window.scrollTo({

            top: 0,

            behavior: "auto"

        });
    }


    function handleLogout() {

        logout();

        navigate("dashboard");
    }


    if (loading) {

        return (

            <div className="app-loading-screen">

                <div className="app-loading-brand">

                    <Radio size={42} />

                    <h1>Krikbuzz Live</h1>

                </div>

                <LoaderCircle

                    size={32}

                    className="spinning"

                />

                <p>Loading your cricket experience...</p>

            </div>

        );
    }


    if (page === "login" && !user) {

        return (

            <Login

                onNavigate={navigate}

                onSuccess={() => navigate("dashboard")}

            />

        );
    }


    if (page === "register" && !user) {

        return (

            <Register

                onNavigate={navigate}

                onSuccess={() => navigate("login")}

            />

        );
    }


    return (

        <Dashboard

            key={user?.id || "guest"}

            user={user}

            token={user ? token : null}

            onNavigate={navigate}

            onLogout={handleLogout}

        />

    );
}
