/* 
   Aura - Premium Doctor Appointment Platform JavaScript Actions
   Integrates: Lenis, GSAP, ScrollTrigger, Swiper, Custom Interactions
*/

document.addEventListener("DOMContentLoaded", () => {
    const APP_BASE_URL = new URL(".", window.location.href);

    function resolveAppUrl(path) {
        return new URL(path.replace(/^\/+/, ""), APP_BASE_URL).toString();
    }

    function apiUrl(path) {
        return resolveAppUrl(`api/${path.replace(/^\/+/, "")}`);
    }

    // Resolve login and signup links dynamically
    document.querySelectorAll('a[href*="login.html"]').forEach(el => {
        el.href = resolveAppUrl("login.html");
    });
    document.querySelectorAll('a[href*="signup.html"]').forEach(el => {
        el.href = resolveAppUrl("signup.html");
    });

    const authState = {
        token: localStorage.getItem("auraToken") || ""
    };
    const bookingState = {
        selectedSpecialty: "Cardiology",
        selectedDoctorName: "Dr. Evelyn Sinclair",
        selectedDoctorFee: "$180.00",
        selectedTimeBlock: "Today, 09:00 AM"
    };

    const authStatus = document.getElementById("authStatus");
    const bookingStatus = document.getElementById("bookingStatus");
    const confirmBookingBtn = document.getElementById("confirmBookingBtn");
    const loginForm = document.getElementById("loginForm");
    const registerForm = document.getElementById("registerForm");
    const registerSubmitBtn = document.getElementById("registerSubmitBtn");
    const resendOtpBtn = document.getElementById("resendOtpBtn");
    const otpSection = document.getElementById("otpSection");
    const registerOtp = document.getElementById("registerOtp");
    const authCard = document.getElementById("authCard");
    const stepAccount = document.getElementById("stepAccount");
    const stepOtp = document.getElementById("stepOtp");
    const stepDone = document.getElementById("stepDone");
    const authTabs = document.querySelectorAll(".auth-tab");
    const registrationState = {
        initiated: false,
        email: ""
    };

    function bindPasswordToggles() {
        document.querySelectorAll("[data-password-toggle]").forEach((button) => {
            const inputId = button.getAttribute("data-password-toggle");
            const input = document.getElementById(inputId);
            if (!input) {
                return;
            }

            button.addEventListener("click", () => {
                const isPassword = input.getAttribute("type") === "password";
                input.setAttribute("type", isPassword ? "text" : "password");
                const icon = button.querySelector("i");
                if (icon) {
                    icon.className = isPassword ? "fa-regular fa-eye-slash" : "fa-regular fa-eye";
                }
            });
        });
    }

    function setStatus(element, message, type = "info") {
        if (!element) {
            return;
        }
        element.classList.remove("status-success", "status-error", "status-info");
        element.classList.add(`status-${type}`);
        element.textContent = message;
    }

    function authHeaders(extraHeaders = {}) {
        return {
            ...extraHeaders,
            ...(authState.token ? { Authorization: `Bearer ${authState.token}` } : {})
        };
    }

    function decodeJwtPayload(token) {
        if (!token || typeof token !== "string") {
            return {};
        }

        const parts = token.split(".");
        if (parts.length < 2) {
            return {};
        }

        try {
            const normalized = parts[1].replace(/-/g, "+").replace(/_/g, "/");
            const padded = normalized.padEnd(Math.ceil(normalized.length / 4) * 4, "=");
            return JSON.parse(atob(padded));
        } catch (error) {
            return {};
        }
    }

    function resolveDashboardPage(role) {
        switch ((role || "").toUpperCase()) {
            case "ADMIN":
                return "admin-dashboard.html";
            case "PATIENT":
                return "patient-dashboard.html";
            case "DOCTOR":
            default:
                return "dashboard.html";
        }
    }

    async function requestJson(url, options = {}) {
        const { redirectOn401 = false, headers = {}, ...fetchOptions } = options;
        const response = await fetch(apiUrl(url), {
            ...fetchOptions,
            headers: {
                "Content-Type": "application/json",
                ...authHeaders(headers)
            }
        });

        const contentType = response.headers.get("content-type") || "";
        const payload = contentType.includes("application/json")
            ? await response.json()
            : await response.text();

        if (!response.ok) {
            if (response.status === 401 && redirectOn401) {
                window.location.href = resolveAppUrl("401.html");
            }
            const errorMessage =
                typeof payload === "string"
                    ? payload
                    : payload?.message || payload?.error || "Request failed";
            throw new Error(errorMessage);
        }

        return payload;
    }

    function getBookingInputs() {
        return {
            patientName: document.getElementById("bookingName")?.value.trim() || "",
            patientEmail: document.getElementById("bookingEmail")?.value.trim() || ""
        };
    }

    function parseSelectedTimeBlock(label) {
        const parts = label.split(", ");
        const timePart = parts[1] || "09:00 AM";
        const [clock, meridiem] = timePart.split(" ");
        const [hourText, minuteText] = clock.split(":");
        let hour = Number(hourText);
        const minute = Number(minuteText);

        if (meridiem === "PM" && hour !== 12) {
            hour += 12;
        }
        if (meridiem === "AM" && hour === 12) {
            hour = 0;
        }

        const now = new Date();
        const bookingDate = new Date(now.getFullYear(), now.getMonth(), now.getDate(), hour, minute, 0, 0);
        if (bookingDate.getTime() <= now.getTime()) {
            bookingDate.setDate(bookingDate.getDate() + 1);
        }

        const pad = (value) => String(value).padStart(2, "0");
        return `${bookingDate.getFullYear()}-${pad(bookingDate.getMonth() + 1)}-${pad(bookingDate.getDate())}T${pad(bookingDate.getHours())}:${pad(bookingDate.getMinutes())}:00`;
    }

    function updateAuthMode(mode) {
        authTabs.forEach((tab) => {
            tab.classList.toggle("active", tab.getAttribute("data-auth-tab") === mode);
        });

        document.querySelectorAll(".auth-form").forEach((form) => {
            form.classList.toggle("active", form.getAttribute("data-auth-form") === mode);
        });
    }

    async function loginPatient(event) {
        event.preventDefault();

        try {
            const formData = new FormData(loginForm);
            const token = await requestJson("auth/login", {
                method: "POST",
                body: JSON.stringify({
                    email: formData.get("email"),
                    password: formData.get("password")
                }),
                headers: {}
            });

            authState.token = typeof token === "string" ? token : String(token);
            localStorage.setItem("auraToken", authState.token);
            setStatus(authStatus, "Login successful. Redirecting to home...", "success");
            const role = decodeJwtPayload(authState.token).role || "DOCTOR";
            setTimeout(() => {
                window.location.href = resolveAppUrl(resolveDashboardPage(role));
            }, 1000);
        } catch (error) {
            setStatus(authStatus, error.message, "error");
        }
    }

    const registrationStagesUI = {
        account: {
            left: {
                eyebrow: '<span class="dynamic-eyebrow-dot"></span> Secure patient onboarding',
                title: 'Create once, verify fast, then start booking.',
                copy: 'This staged signup flow is designed for clarity. First you submit your account details, then we send a one-time password to your email, and finally you verify the code to activate your account.',
                points: [
                    { icon: 'fa-shield-heart', title: 'Backend OTP flow', desc: 'Your registration is not completed until the OTP is verified by the live backend.' },
                    { icon: 'fa-circle-nodes', title: 'Role-ready account', desc: 'The same account can later route into patient, doctor, or admin experiences.' },
                    { icon: 'fa-calendar-check', title: 'Starts the booking journey', desc: 'Once verified, the account is ready for appointment booking and payment flows.' }
                ]
            },
            right: {
                title: "Create Account",
                subtitle: "Use your email address to receive the verification OTP."
            }
        },
        otp: {
            left: {
                eyebrow: '<span class="dynamic-eyebrow-dot"></span> Email Verification',
                title: 'Protecting your medical profile.',
                copy: 'We have dispatched a one-time authorization code to your email. This verification step guarantees that only you have access to your personal health records.',
                points: [
                    { icon: 'fa-envelope-open-text', title: 'Check Your Inbox', desc: "Look for a message from Doc JeevaCare. Don't forget to check spam if it hasn't arrived." },
                    { icon: 'fa-key', title: 'Enter Secure OTP', desc: 'Input the 6-digit code on the right panel to confirm ownership of the email account.' },
                    { icon: 'fa-clock-rotate-left', title: 'OTP Expiration', desc: 'For maximum security, this code expires in 10 minutes. Click resend if needed.' }
                ]
            },
            right: {
                title: "Verify Your Email",
                subtitle: "Please enter the 6-digit code sent to your email to verify your identity."
            }
        },
        done: {
            left: {
                eyebrow: '<span class="dynamic-eyebrow-dot"></span> Registration Complete',
                title: 'Welcome to Doc JeevaCare.',
                copy: 'Your profile has been fully authenticated. You are now being redirected to the login portal where you can start scheduling appointments.',
                points: [
                    { icon: 'fa-circle-check', title: 'Account Activated', desc: "You're verified and ready to configure your profile details." },
                    { icon: 'fa-wand-magic-sparkles', title: 'Tailored Experience', desc: 'Our systems are curating patient dashboard settings aligned to your health journey.' },
                    { icon: 'fa-arrow-trend-up', title: 'Safe Redirection', desc: 'We are securely passing your credentials back to the login portal.' }
                ]
            },
            right: {
                title: "All Set!",
                subtitle: "Your email has been verified. Redirecting to sign in..."
            }
        }
    };

    function updateRegistrationStageUI(stageName) {
        const stage = registrationStagesUI[stageName];
        if (!stage) return;

        // Dynamic Form Titles (Right Pane)
        const formTitle = document.getElementById("formTitle");
        const formSubtitle = document.getElementById("formSubtitle");
        if (formTitle) formTitle.textContent = stage.right.title;
        if (formSubtitle) formSubtitle.textContent = stage.right.subtitle;

        // Dynamic Info Side (Left Pane)
        const dynamicContentArea = document.getElementById("dynamicContentArea");
        if (!dynamicContentArea) return;

        if (typeof gsap !== "undefined") {
            gsap.to(dynamicContentArea, {
                opacity: 0,
                y: -15,
                duration: 0.35,
                ease: "power2.in",
                onComplete: () => {
                    const eyebrow = document.getElementById("dynamicEyebrow");
                    const title = document.getElementById("dynamicTitle");
                    const copy = document.getElementById("dynamicCopy");
                    const pointsContainer = document.getElementById("dynamicPoints");

                    if (eyebrow) eyebrow.innerHTML = stage.left.eyebrow;
                    if (title) title.textContent = stage.left.title;
                    if (copy) copy.textContent = stage.left.copy;

                    if (pointsContainer) {
                        pointsContainer.innerHTML = stage.left.points.map(pt => `
                            <div class="dynamic-point">
                                <div class="dynamic-point-icon">
                                    <i class="fa-solid ${pt.icon}"></i>
                                </div>
                                <div class="dynamic-point-text">
                                    <strong>${pt.title}</strong>
                                    <span>${pt.desc}</span>
                                </div>
                            </div>
                        `).join("");
                    }

                    gsap.fromTo(dynamicContentArea,
                        { opacity: 0, y: 15 },
                        { opacity: 1, y: 0, duration: 0.5, ease: "power2.out" }
                    );
                }
            });
        } else {
            // Fallback if GSAP is not present on the loading page
            const eyebrow = document.getElementById("dynamicEyebrow");
            const title = document.getElementById("dynamicTitle");
            const copy = document.getElementById("dynamicCopy");
            const pointsContainer = document.getElementById("dynamicPoints");

            if (eyebrow) eyebrow.innerHTML = stage.left.eyebrow;
            if (title) title.textContent = stage.left.title;
            if (copy) copy.textContent = stage.left.copy;

            if (pointsContainer) {
                pointsContainer.innerHTML = stage.left.points.map(pt => `
                    <div class="dynamic-point">
                        <div class="dynamic-point-icon">
                            <i class="fa-solid ${pt.icon}"></i>
                        </div>
                        <div class="dynamic-point-text">
                            <strong>${pt.title}</strong>
                            <span>${pt.desc}</span>
                        </div>
                    </div>
                `).join("");
            }
        }
    }

    function setRegistrationStep(active) {
        registrationState.initiated = active;

        const accountFields = document.getElementById("accountFields");
        const otpFields = document.getElementById("otpFields");

        const nameInput = document.getElementById("registerName");
        const emailInput = document.getElementById("registerEmail");
        const passwordInput = document.getElementById("registerPassword");
        const otpInput = document.getElementById("registerOtp");

        // Handle required validation attributes dynamically to prevent browser blockages
        if (active) {
            if (nameInput) nameInput.removeAttribute("required");
            if (emailInput) emailInput.removeAttribute("required");
            if (passwordInput) passwordInput.removeAttribute("required");
            if (otpInput) otpInput.setAttribute("required", "");
        } else {
            if (nameInput) nameInput.setAttribute("required", "");
            if (emailInput) emailInput.setAttribute("required", "");
            if (passwordInput) passwordInput.setAttribute("required", "");
            if (otpInput) otpInput.removeAttribute("required");
        }

        if (otpSection) {
            otpSection.style.display = active ? "block" : "none";
        }
        if (authCard) {
            authCard.classList.toggle("is-otp", active);
        }
        if (stepAccount) {
            stepAccount.classList.toggle("active", !active);
            stepAccount.classList.toggle("complete", active);
        }
        if (stepOtp) {
            stepOtp.classList.toggle("active", active);
            stepOtp.classList.toggle("complete", false);
        }
        if (stepDone) {
            stepDone.classList.toggle("active", false);
            stepDone.classList.toggle("complete", false);
        }
        if (registerSubmitBtn) {
            registerSubmitBtn.innerHTML = active ? '<span>Verify OTP</span> <i class="fa-solid fa-circle-check"></i>' : '<span>Send OTP</span> <i class="fa-solid fa-arrow-right"></i>';
        }
        if (resendOtpBtn) {
            resendOtpBtn.style.display = active ? "block" : "none";
        }

        // Animate field swapping with GSAP
        if (typeof gsap !== "undefined" && accountFields && otpFields) {
            const outFields = active ? accountFields : otpFields;
            const inFields = active ? otpFields : accountFields;

            gsap.to(outFields, {
                opacity: 0,
                y: -10,
                duration: 0.25,
                onComplete: () => {
                    outFields.style.display = "none";
                    inFields.style.display = "flex";
                    gsap.fromTo(inFields,
                        { opacity: 0, y: 10 },
                        { opacity: 1, y: 0, duration: 0.35 }
                    );
                }
            });
        } else {
            // Fallback if GSAP is not present
            if (accountFields) accountFields.style.display = active ? "none" : "flex";
            if (otpFields) otpFields.style.display = active ? "flex" : "none";
        }

        // Trigger dynamic side content change
        updateRegistrationStageUI(active ? "otp" : "account");
    }

    async function sendRegistrationOtp(formData) {
        const response = await requestJson("auth/register", {
            method: "POST",
            body: JSON.stringify({
                name: formData.get("name"),
                email: formData.get("email"),
                password: formData.get("password")
            }),
            headers: {}
        });

        registrationState.email = String(formData.get("email") || "").trim();
        setRegistrationStep(true);
        const responseText = typeof response === "string" ? response : String(response || "");
        const fallbackCode = responseText.match(/\b(\d{6})\b/);
        if (registerOtp) {
            registerOtp.value = fallbackCode ? fallbackCode[1] : "";
            registerOtp.focus();
        }
        setStatus(authStatus, responseText || "Verification code sent to your email.", "success");
    }

    async function verifyRegistrationOtp() {
        const otp = registerOtp?.value.trim() || "";
        if (!registrationState.email) {
            setStatus(authStatus, "Please request a new OTP first.", "error");
            setRegistrationStep(false);
            return;
        }
        if (!otp) {
            setStatus(authStatus, "Please enter the OTP sent to your email.", "error");
            return;
        }

        const response = await requestJson("auth/register/verify", {
            method: "POST",
            body: JSON.stringify({
                email: registrationState.email,
                otp
            }),
            headers: {}
        });

        setStatus(authStatus, typeof response === "string" ? response : "Registration verified successfully.", "success");
        if (stepOtp) {
            stepOtp.classList.remove("active");
            stepOtp.classList.add("complete");
        }
        if (stepDone) {
            stepDone.classList.add("active");
        }
        if (registerForm) {
            registerForm.reset();
        }
        
        // Trigger done stage display
        updateRegistrationStageUI("done");
        
        registrationState.email = "";
        setTimeout(() => {
            window.location.href = resolveAppUrl("login.html");
        }, 1500);
    }

    async function registerPatient(event) {
        event.preventDefault();

        try {
            if (!registrationState.initiated) {
                const formData = new FormData(registerForm);
                await sendRegistrationOtp(formData);
                return;
            }

            await verifyRegistrationOtp();
        } catch (error) {
            setStatus(authStatus, error.message, "error");
        }
    }

    async function verifyPaymentOnServer(paymentResponse) {
        await requestJson("payment/verify", {
            method: "POST",
            body: JSON.stringify({
                orderId: paymentResponse.razorpay_order_id,
                paymentId: paymentResponse.razorpay_payment_id,
                signature: paymentResponse.razorpay_signature
            }),
            redirectOn401: true
        });
    }

    async function openRazorpayCheckout(payment, appointment) {
        if (!window.Razorpay) {
            throw new Error("Razorpay checkout script is not loaded.");
        }

        const options = {
            key: payment.razorpayKeyId,
            amount: payment.amountInPaise,
            currency: payment.currency || "INR",
            name: "Aura",
            description: `Consultation with ${bookingState.selectedDoctorName}`,
            order_id: payment.razorpayOrderId,
            prefill: {
                name: appointment.patientName || "",
                email: appointment.patientEmail || ""
            },
            theme: {
                color: "#B89C74"
            },
            handler: async (response) => {
                await verifyPaymentOnServer(response);
                setStatus(bookingStatus, "Payment verified successfully. Your appointment is confirmed.", "success");
            }
        };

        const checkout = new Razorpay(options);
        checkout.on("payment.failed", (response) => {
            const reason = response?.error?.description || "Payment failed.";
            setStatus(bookingStatus, reason, "error");
        });
        checkout.open();
    }

    async function bookAndPay() {
        if (!authState.token) {
            setStatus(bookingStatus, "Please login first. Redirecting to login...", "error");
            setTimeout(() => {
                window.location.href = resolveAppUrl("login.html");
            }, 1200);
            return;
        }

        const inputs = getBookingInputs();
        if (!inputs.patientName || !inputs.patientEmail) {
            setStatus(bookingStatus, "Please add your name and email before confirming the booking.", "error");
            return;
        }

        try {
            confirmBookingBtn.disabled = true;
            setStatus(bookingStatus, "Creating your appointment...", "info");

            const appointment = await requestJson("patient/book", {
                method: "POST",
                body: JSON.stringify({
                    patientName: inputs.patientName,
                    patientEmail: inputs.patientEmail,
                    doctorName: bookingState.selectedDoctorName,
                    appointmentTime: parseSelectedTimeBlock(bookingState.selectedTimeBlock)
                }),
                redirectOn401: true
            });

            setStatus(bookingStatus, "Appointment created. Opening Razorpay checkout...", "info");

            const payment = await requestJson(`payment/create/${appointment.id}`, {
                method: "POST",
                headers: {},
                redirectOn401: true
            });

            await openRazorpayCheckout(payment, appointment);
        } catch (error) {
            setStatus(bookingStatus, error.message, "error");
        } finally {
            confirmBookingBtn.disabled = false;
        }
    }

    authTabs.forEach((tab) => {
        tab.addEventListener("click", () => updateAuthMode(tab.getAttribute("data-auth-tab")));
    });

    loginForm?.addEventListener("submit", loginPatient);
    registerForm?.addEventListener("submit", registerPatient);
    resendOtpBtn?.addEventListener("click", async () => {
        try {
            if (!registerForm) {
                return;
            }

            const formData = new FormData(registerForm);
            await sendRegistrationOtp(formData);
            setStatus(authStatus, "A fresh OTP has been sent to your email.", "success");
        } catch (error) {
            setStatus(authStatus, error.message, "error");
        }
    });
    confirmBookingBtn?.addEventListener("click", bookAndPay);
    bindPasswordToggles();

    // --- 1. Loading Screen Animation ---
    const loader = document.getElementById("loader");
    const percentSpan = document.querySelector(".loader-percent");
    let progress = 0;
    
    if (sessionStorage.getItem("visited")) {
        // Skip loader instantly
        if (loader) loader.style.display = "none";
        initOnLoadAnimations();
    } else {
        // Run loader animation on first visit
        sessionStorage.setItem("visited", "true");
        const progressInterval = setInterval(() => {
            progress += Math.floor(Math.random() * 8) + 2;
            if (progress >= 100) {
                progress = 100;
                clearInterval(progressInterval);
                
                // Fade out loader
                setTimeout(() => {
                    if (loader) loader.classList.add("fade-out");
                    initOnLoadAnimations();
                }, 500);
            }
            if (percentSpan) percentSpan.textContent = `${progress}%`;
        }, 40);
    }


    // --- 2. Custom Cursor ---
    const cursor = document.querySelector(".custom-cursor");
    const follower = document.querySelector(".custom-cursor-follower");
    
    let mouseX = 0, mouseY = 0;
    let followerX = 0, followerY = 0;
    
    if (cursor) {
        document.addEventListener("mousemove", (e) => {
            mouseX = e.clientX;
            mouseY = e.clientY;
            
            // Instant cursor move
            cursor.style.left = `${mouseX}px`;
            cursor.style.top = `${mouseY}px`;
        });
    }
    
    // Follower smooth lag animation
    function updateFollower() {
        if (!follower) return;
        const speed = 0.15; // smooth lag speed
        followerX += (mouseX - followerX) * speed;
        followerY += (mouseY - followerY) * speed;
        
        follower.style.left = `${followerX}px`;
        follower.style.top = `${followerY}px`;
        
        requestAnimationFrame(updateFollower);
    }
    
    if (follower) {
        updateFollower();
    }
    
    // Hover expansions on buttons and links
    const interactiveElements = document.querySelectorAll("a, button, .spec-option, .doc-select-item, .time-block-option, .faq-trigger, .filter-tab");
    interactiveElements.forEach((el) => {
        el.addEventListener("mouseenter", () => {
            if (cursor) {
                cursor.style.transform = "translate(-50%, -50%) scale(2.5)";
                cursor.style.backgroundColor = "transparent";
                cursor.style.border = "1px solid var(--accent-color)";
            }
            if (follower) {
                follower.style.transform = "translate(-50%, -50%) scale(1.5)";
                follower.style.borderColor = "transparent";
            }
        });
        
        el.addEventListener("mouseleave", () => {
            if (cursor) {
                cursor.style.transform = "translate(-50%, -50%) scale(1)";
                cursor.style.backgroundColor = "var(--accent-color)";
                cursor.style.border = "none";
            }
            if (follower) {
                follower.style.transform = "translate(-50%, -50%) scale(1)";
                follower.style.borderColor = "rgba(184, 156, 116, 0.4)";
            }
        });
    });


    // --- 3. Magnetic Hover & Button Attractions ---
    const magneticBtns = document.querySelectorAll(".magnetic-btn");
    magneticBtns.forEach((btn) => {
        btn.addEventListener("mousemove", (e) => {
            const rect = btn.getBoundingClientRect();
            const x = e.clientX - rect.left - rect.width / 2;
            const y = e.clientY - rect.top - rect.height / 2;
            
            // Move button slightly towards cursor
            btn.style.transform = `translate(${x * 0.3}px, ${y * 0.3}px)`;
        });
        
        btn.addEventListener("mouseleave", () => {
            btn.style.transform = "translate(0px, 0px)";
        });
    });


    // --- 4. Lenis Smooth Scroll ---
    const lenis = new Lenis({
        duration: 1.2,
        easing: (t) => Math.min(1, 1.001 - Math.pow(2, -10 * t)),
        smoothWheel: true
    });

    function scrollFn(time) {
        lenis.raf(time);
        requestAnimationFrame(scrollFn);
    }
    requestAnimationFrame(scrollFn);


    // --- 5. GSAP ScrollTrigger Configurations ---
    gsap.registerPlugin(ScrollTrigger);

    // Navbar Scroll resizing
    ScrollTrigger.create({
        start: "top -50",
        onEnter: () => document.querySelector(".navbar").classList.add("scrolled"),
        onLeaveBack: () => document.querySelector(".navbar").classList.remove("scrolled"),
    });

    // Hero Text revealing
    function initOnLoadAnimations() {
        gsap.from(".hero-badge-pill", {
            y: -20,
            opacity: 0,
            duration: 1,
            ease: "power3.out"
        });

        gsap.from(".hero-heading", {
            y: 50,
            opacity: 0,
            duration: 1.2,
            delay: 0.1,
            ease: "power4.out"
        });
        
        gsap.from(".hero-subheading", {
            y: 30,
            opacity: 0,
            duration: 1.2,
            delay: 0.3,
            ease: "power4.out"
        });
        
        gsap.from(".hero-cta", {
            y: 30,
            opacity: 0,
            duration: 1.2,
            delay: 0.5,
            ease: "power4.out"
        });
        
        gsap.from(".hero-checklist", {
            y: 20,
            opacity: 0,
            duration: 1.2,
            delay: 0.6,
            ease: "power4.out"
        });
        
        gsap.from(".hero-image-container", {
            scale: 0.95,
            opacity: 0,
            duration: 1.4,
            delay: 0.2,
            ease: "power4.out"
        });

        // Floating badge cards animation on entry
        gsap.from(".floating-badge-card", {
            scale: 0.8,
            opacity: 0,
            stagger: 0.15,
            duration: 1.2,
            delay: 0.6,
            ease: "elastic.out(1, 0.75)"
        });

        gsap.from(".search-bar-card", {
            y: 40,
            opacity: 0,
            duration: 1.2,
            delay: 0.8,
            ease: "power4.out"
        });

        gsap.from(".hero-stats-row", {
            y: 40,
            opacity: 0,
            duration: 1.2,
            delay: 1.0,
            ease: "power4.out",
            onComplete: () => {
                animateCounters();
            }
        });
    }

    // Scroll reveal generic classes
    const reveals = document.querySelectorAll(".scroll-reveal");
    reveals.forEach((element) => {
        gsap.from(element, {
            scrollTrigger: {
                trigger: element,
                start: "top 85%",
                toggleActions: "play none none none"
            },
            y: 50,
            opacity: 0,
            duration: 1,
            ease: "power3.out"
        });
    });

    // Parallax on Floating Cards during mouse move
    const rightVisual = document.querySelector(".hero-image-container");
    if (rightVisual) {
        rightVisual.addEventListener("mousemove", (e) => {
            const rect = rightVisual.getBoundingClientRect();
            const x = (e.clientX - rect.left) / rect.width - 0.5;
            const y = (e.clientY - rect.top) / rect.height - 0.5;
            
            const floaters = document.querySelectorAll(".floating-badge-card");
            floaters.forEach((floater) => {
                const speed = floater.getAttribute("data-speed") || 1;
                gsap.to(floater, {
                    x: x * 30 * speed,
                    y: y * 30 * speed,
                    duration: 0.8,
                    ease: "power2.out"
                });
            });
        });

        rightVisual.addEventListener("mouseleave", () => {
            const floaters = document.querySelectorAll(".floating-badge-card");
            floaters.forEach((floater) => {
                gsap.to(floater, {
                    x: 0,
                    y: 0,
                    duration: 1,
                    ease: "power3.out"
                });
            });
        });
    }

    // --- 6. Count-up Stats Animation ---
    function animateCounters() {
        const counters = document.querySelectorAll(".count-up");
        counters.forEach((counter) => {
            const target = +counter.getAttribute("data-target");
            
            gsap.to(counter, {
                innerText: target,
                duration: 2.5,
                snap: { innerText: 1 },
                ease: "power4.out"
            });
        });
    }


    // --- 7. Timeline Step Progress Line Reveal ---
    const activeLine = document.querySelector(".steps-progress-line-active");
    const newSteps = document.querySelectorAll(".step-item-new");
    
    if (activeLine && newSteps.length > 0) {
        ScrollTrigger.create({
            trigger: ".how-steps-container",
            start: "top 70%",
            end: "bottom 30%",
            scrub: true,
            onUpdate: (self) => {
                const progressPercentage = self.progress * 100;
                activeLine.style.height = `${progressPercentage}%`;
                
                // Highlight active step bubble
                newSteps.forEach((step, idx) => {
                    const stepThreshold = (idx / (newSteps.length - 1));
                    if (self.progress >= stepThreshold - 0.05) {
                        step.classList.add("active-step");
                    } else {
                        step.classList.remove("active-step");
                    }
                });
            }
        });
    }


    // --- 8. Doctor Filtering Mechanism ---
    const filterTabs = document.querySelectorAll(".filter-tab");
    const docCards = document.querySelectorAll(".doctor-card");
    
    filterTabs.forEach((tab) => {
        tab.addEventListener("click", () => {
            // Remove active status
            filterTabs.forEach(t => t.classList.remove("active"));
            tab.classList.add("active");
            
            const category = tab.getAttribute("data-filter");
            
            docCards.forEach((card) => {
                const docCat = card.getAttribute("data-category");
                
                if (category === "all" || docCat === category) {
                    gsap.to(card, {
                        scale: 1,
                        opacity: 1,
                        duration: 0.5,
                        display: "block",
                        ease: "power3.out"
                    });
                } else {
                    gsap.to(card, {
                        scale: 0.8,
                        opacity: 0,
                        duration: 0.4,
                        display: "none",
                        ease: "power3.out"
                    });
                }
            });
        });
    });


    // --- 9. SVG Shield Draw-in on Scroll ---
    const shieldPath = document.querySelector(".shield-path");
    if (shieldPath) {
        gsap.fromTo(shieldPath, 
            { strokeDasharray: 500, strokeDashoffset: 500 },
            {
                strokeDashoffset: 0,
                duration: 2,
                ease: "power3.out",
                scrollTrigger: {
                    trigger: ".security-records-section",
                    start: "top 70%"
                }
            }
        );
    }


    // --- 10. Swiper Testimonials Slider ---
    new Swiper(".testimonials-slider", {
        slidesPerView: 2,
        spaceBetween: 30,
        loop: true,
        autoplay: {
            delay: 4000,
            disableOnInteraction: false,
        },
        pagination: {
            el: ".swiper-pagination",
            clickable: true,
        },
        speed: 800,
        breakpoints: {
            0: {
                slidesPerView: 1,
                spaceBetween: 20
            },
            768: {
                slidesPerView: 2,
                spaceBetween: 30
            }
        }
    });


    // --- 11. FAQ Accordion Dropdowns ---
    const faqItems = document.querySelectorAll(".faq-item");
    faqItems.forEach((item) => {
        const trigger = item.querySelector(".faq-trigger-new");
        const content = item.querySelector(".faq-content");
        
        trigger.addEventListener("click", () => {
            const isActive = item.classList.contains("active");
            
            // Close all
            faqItems.forEach(i => {
                i.classList.remove("active");
                i.querySelector(".faq-content").style.maxHeight = "0px";
            });
            
            // Open clicked
            if (!isActive) {
                item.classList.add("active");
                content.style.maxHeight = `${content.scrollHeight}px`;
            }
        });
    });


    // --- 12. Interactive Booking Wizard Panel Simulation ---
    const stepNavs = document.querySelectorAll(".step-nav-item");
    const stepPanels = document.querySelectorAll(".step-panel");
    const nextBtns = document.querySelectorAll(".next-step-btn");
    const prevBtns = document.querySelectorAll(".prev-step-btn");
    
    let currentWizardStep = 1;
    
    // Booking Form State Variables
    // Select Specialty handler
    const specOptions = document.querySelectorAll(".spec-option");
    specOptions.forEach((option) => {
        option.addEventListener("click", () => {
            specOptions.forEach(opt => opt.classList.remove("active"));
            option.classList.add("active");
            
            bookingState.selectedSpecialty = option.querySelector("span").textContent;
            
            // Dynamic updates to doctor choice depending on specialty
            updateDocListForSpecialty(option.getAttribute("data-specialty"));
        });
    });

    // Dynamic doc update helper
    function updateDocListForSpecialty(specKey) {
        const docList = document.querySelector(".doctor-select-list");
        if (specKey === "cardiology") {
            docList.innerHTML = `
                <div class="doc-select-item active" data-doc-id="1">
                    <img src="https://images.unsplash.com/photo-1559839734-2b71ea197ec2?q=80&w=100&auto=format&fit=crop" alt="Dr. Sinclair">
                    <div class="info">
                        <h5>Dr. Evelyn Sinclair</h5>
                        <p>Cardiology Specialist • $180/hr</p>
                    </div>
                    <i class="fa-solid fa-circle-check select-check"></i>
                </div>
            `;
            bookingState.selectedDoctorName = "Dr. Evelyn Sinclair";
            bookingState.selectedDoctorFee = "$180.00";
        } else if (specKey === "neurology") {
            docList.innerHTML = `
                <div class="doc-select-item active" data-doc-id="2">
                    <img src="https://images.unsplash.com/photo-1622253692010-333f2da6031d?q=80&w=100&auto=format&fit=crop" alt="Dr. Vance">
                    <div class="info">
                        <h5>Dr. Marcus Vance</h5>
                        <p>Neurologist • $220/hr</p>
                    </div>
                    <i class="fa-solid fa-circle-check select-check"></i>
                </div>
            `;
            bookingState.selectedDoctorName = "Dr. Marcus Vance";
            bookingState.selectedDoctorFee = "$220.00";
        } else {
            docList.innerHTML = `
                <div class="doc-select-item active" data-doc-id="3">
                    <img src="https://images.unsplash.com/photo-1594824813573-246434de83fb?q=80&w=100&auto=format&fit=crop" alt="Dr. Clara Sterling">
                    <div class="info">
                        <h5>Dr. Clara Sterling</h5>
                        <p>Specialist • $150/hr</p>
                    </div>
                    <i class="fa-solid fa-circle-check select-check"></i>
                </div>
            `;
            bookingState.selectedDoctorName = "Dr. Clara Sterling";
            bookingState.selectedDoctorFee = "$150.00";
        }
        
        // Re-attach listeners to new doc elements
        attachDocItemListeners();
    }

    function attachDocItemListeners() {
        const docItems = document.querySelectorAll(".doc-select-item");
        docItems.forEach((item) => {
            item.addEventListener("click", () => {
                docItems.forEach(i => i.classList.remove("active"));
                item.classList.add("active");
                
                bookingState.selectedDoctorName = item.querySelector("h5").textContent;
                bookingState.selectedDoctorFee = item.querySelector("p").textContent.split("•")[1].trim().split("/")[0];
            });
        });
    }
    attachDocItemListeners();

    // Time slots selection
    const timeOptions = document.querySelectorAll(".time-block-option");
    timeOptions.forEach((opt) => {
        opt.addEventListener("click", () => {
            timeOptions.forEach(o => o.classList.remove("active"));
            opt.classList.add("active");
            
            bookingState.selectedTimeBlock = `Today, ${opt.getAttribute("data-time")}`;
        });
    });

    // Navigation triggers
    nextBtns.forEach((btn) => {
        btn.addEventListener("click", () => {
            if (currentWizardStep < 4) {
                currentWizardStep++;
                changeWizardStep(currentWizardStep);
            }
        });
    });

    prevBtns.forEach((btn) => {
        btn.addEventListener("click", () => {
            if (currentWizardStep > 1) {
                currentWizardStep--;
                changeWizardStep(currentWizardStep);
            }
        });
    });

    function changeWizardStep(step) {
        // Update Nav headers
        stepNavs.forEach(nav => {
            if (parseInt(nav.getAttribute("data-step")) === step) {
                nav.classList.add("active");
            } else {
                nav.classList.remove("active");
            }
        });
        
        // Update summary values right before final screen
        if (step === 4) {
            document.getElementById("summary-spec").textContent = bookingState.selectedSpecialty;
            document.getElementById("summary-doc").textContent = bookingState.selectedDoctorName;
            document.getElementById("summary-time").textContent = bookingState.selectedTimeBlock;
            document.getElementById("summary-fee").textContent = bookingState.selectedDoctorFee;
        }

        // Update Panels
        stepPanels.forEach(panel => {
            if (parseInt(panel.getAttribute("data-step-panel")) === step) {
                panel.classList.add("active");
            } else {
                panel.classList.remove("active");
            }
        });
    }

    // --- 13. Scrollspy active link tracking ---
    const navItems = document.querySelectorAll(".nav-link-item");
    const sections = document.querySelectorAll("section[id]");

    function scrollSpy() {
        let currentSectionId = "";
        
        sections.forEach(section => {
            const sectionTop = section.offsetTop;
            // Subtract offset of 100px to account for the sticky header
            if (window.scrollY >= sectionTop - 120) {
                currentSectionId = section.getAttribute("id");
            }
        });

        if (currentSectionId) {
            navItems.forEach(item => {
                if (item.getAttribute("href") === `#${currentSectionId}`) {
                    item.classList.add("active");
                } else {
                    item.classList.remove("active");
                }
            });
        }
    }

    window.addEventListener("scroll", scrollSpy);
    scrollSpy(); // Initial call

});
