
import {

    createContext,

    useContext,

    useState,

    useEffect,

    useCallback,

    useRef

} from "react";

import {

    loginUser,

    registerUser,

    getCurrentUser

} from "../services/api";


const AuthContext = createContext(null);

const TOKEN_KEY = "krikbuzz_token";


export function AuthProvider({ children }) {

    const [token, setToken] = useState(

        () => sessionStorage.getItem(TOKEN_KEY)

    );

    const [user, setUser] = useState(null);

    const [loading, setLoading] = useState(true);

    const authGeneration = useRef(0);


    const logout = useCallback(() => {

        authGeneration.current++;

        sessionStorage.removeItem(TOKEN_KEY);

        setToken(null);

        setUser(null);

        setLoading(false);

    }, []);


    useEffect(() => {

        let active = true;

        const generation = authGeneration.current;

        async function restoreSession() {

            const savedToken =
                sessionStorage.getItem(TOKEN_KEY);

            if (!savedToken) {

                if (active) setLoading(false);

                return;
            }

            try {

                const currentUser =
                    await getCurrentUser(savedToken);

                if (

                    active &&

                    generation === authGeneration.current

                ) {

                    setUser(currentUser);

                    setToken(savedToken);
                }

            } catch (exception) {

                if (

                    active &&

                    generation === authGeneration.current

                ) {

                    if (

                        exception.status === 401 ||

                        exception.status === 403

                    ) {

                        logout();

                    } else {

                        setUser(null);
                    }
                }

            } finally {

                if (

                    active &&

                    generation === authGeneration.current

                ) {

                    setLoading(false);
                }
            }
        }

        restoreSession();

        return () => {

            active = false;
        };

    }, [logout]);


    async function login(credentials, password) {

        const loginData =

            typeof credentials === "string"

                ? {

                    email: credentials,

                    password

                }

                : credentials;


        const generation = ++authGeneration.current;

        const response = await loginUser(loginData);

        if (!response?.token) {

            throw new Error(

                "Login failed: authentication token missing."

            );
        }


        const currentUser = await getCurrentUser(

            response.token

        );


        if (generation !== authGeneration.current) {

            throw new Error("Login request cancelled.");
        }


        sessionStorage.setItem(

            TOKEN_KEY,

            response.token

        );

        setToken(response.token);

        setUser(currentUser);

        setLoading(false);

        return response;
    }


    async function register(userData, email, password) {

        const registrationData =

            typeof userData === "string"

                ? {

                    username: userData,

                    email,

                    password

                }

                : userData;


        return registerUser(registrationData);
    }


    return (

        <AuthContext.Provider

            value={{

                user,

                token,

                loading,

                isAuthenticated: Boolean(user && token),

                login,

                register,

                logout

            }}

        >

            {children}

        </AuthContext.Provider>

    );
}


export function useAuth() {

    const context = useContext(AuthContext);

    if (!context) {

        throw new Error(

            "useAuth must be used inside AuthProvider."

        );
    }

    return context;
}


export default AuthContext;
