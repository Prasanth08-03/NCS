import { inject, NgModule, provideAppInitializer, provideBrowserGlobalErrorListeners } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';

import { AppRoutingModule } from './app-routing-module';
import { App } from './app';
import { Landing } from './landing/landing';
import { SharedModule } from './shared/shared-module';

import { Signup } from './signup/signup';
import { MatCardModule } from '@angular/material/card';
import { ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { A11yModule } from "@angular/cdk/a11y";
import {  provideHttpClient, withInterceptors } from '@angular/common/http';
import { Login } from './login/login';
import { VerifyEmail } from './verify-email/verify-email';
import { Home } from './user/home/home';
import { authInterceptor } from './shared/interceptors/auth-interceptor';

import { AuthService } from './shared/services/auth-service';
import { ResetPassword } from './reset-password/reset-password';
import { ForgetPassword } from './forget-password/forget-password';
import { MatFormField } from '@angular/material/form-field';



@NgModule({
  declarations: [
    App,
    Landing,
    Signup,
    Login,
    VerifyEmail,
    Home,
    ForgetPassword,
    ResetPassword,
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    SharedModule,
    MatIconModule,
    ReactiveFormsModule,
    CommonModule,
    MatCardModule,
    A11yModule,
    MatFormField
  
],
  providers: [
    provideAppInitializer(()=>{
     const auth =inject(AuthService);
     return auth.initializeAuth();
    }),
    provideBrowserGlobalErrorListeners(),
    provideHttpClient(withInterceptors([authInterceptor]))

  ],
  bootstrap: [App]
})
export class AppModule { }
