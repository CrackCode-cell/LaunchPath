import {
  Show,
  SignInButton,
  SignUpButton,
  UserButton,
} from '@clerk/react'

function AuthControls() {
  return (
    <div className="auth-controls">
      <Show when="signed-out">
        <SignInButton>
          <button className="auth-secondary-button" type="button">
            Sign in
          </button>
        </SignInButton>

        <SignUpButton>
          <button className="sign-in-button" type="button">
            Sign up
          </button>
        </SignUpButton>
      </Show>

      <Show when="signed-in">
        <UserButton />
      </Show>
    </div>
  )
}

export default AuthControls
